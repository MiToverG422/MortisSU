use super::directory;
use crate::restorecon::{lgetfilecon, lsetfilecon};
use anyhow::{Context, Result, ensure};
use log::{info, warn};
use rustix::mount::{MountFlags, UnmountFlags, mount, mount_bind_recursive, unmount};
use std::{
    collections::BTreeMap,
    ffi::{CString, OsString},
    fs,
    os::unix::fs::{self as unix, FileTypeExt, MetadataExt},
    path::{Path, PathBuf},
};

#[derive(Default)]
pub(super) struct Layers {
    pub overlay: Vec<PathBuf>,
    pub magic: Vec<PathBuf>,
    pub strict: bool,
    pub mirror: bool,
}

pub(super) fn has_replace(path: &Path) -> bool {
    jwalk::WalkDir::new(path)
        .parallelism(jwalk::Parallelism::Serial)
        .skip_hidden(false)
        .follow_links(false)
        .into_iter()
        .any(|entry| entry.is_err() || entry.is_ok_and(|e| e.file_name() == ".replace"))
}

fn direct_overlay(target: &Path, layers: &[PathBuf]) -> Result<()> {
    let mut paths = layers
        .iter()
        .rev()
        .map(|p| p.display().to_string())
        .collect::<Vec<_>>();
    paths.push(target.display().to_string());
    let opts = CString::new(format!("lowerdir={}", paths.join(":")))?;
    mount(
        "overlay",
        target,
        "overlay",
        MountFlags::RDONLY | MountFlags::NODEV | MountFlags::NOSUID,
        opts.as_c_str(),
    )?;
    Ok(())
}

// Some Android kernels reject casefold-capable /data as an OverlayFS lower layer.
// Only on those devices, mirror the module files into bounded tmpfs.
fn mirror(source: &Path, dest: &Path) -> Result<()> {
    let meta = fs::symlink_metadata(source)?;
    if meta.is_dir() {
        fs::create_dir(dest)?;
        for entry in fs::read_dir(source)? {
            let entry = entry?;
            if entry.file_name() != ".replace" {
                mirror(&entry.path(), &dest.join(entry.file_name()))?;
            }
        }
        if source.join(".replace").exists()
            || extattr::lgetxattr(source, "trusted.overlay.opaque").is_ok_and(|v| v == b"y")
        {
            extattr::lsetxattr(
                dest,
                "trusted.overlay.opaque",
                b"y",
                extattr::Flags::empty(),
            )?;
        }
    } else if meta.is_symlink() {
        unix::symlink(fs::read_link(source)?, dest)?;
    } else if whiteout(&meta) {
        rustix::fs::mknodat(
            rustix::fs::CWD,
            dest,
            rustix::fs::FileType::CharacterDevice,
            rustix::fs::Mode::empty(),
            0,
        )?;
    } else {
        ensure!(meta.is_file(), "Unsupported entry {}", source.display());
        fs::copy(source, dest)?;
    }
    unix::lchown(dest, Some(meta.uid()), Some(meta.gid()))?;
    if !meta.is_symlink() {
        fs::set_permissions(dest, meta.permissions())?;
    }
    lsetfilecon(dest, &lgetfilecon(source)?)?;
    Ok(())
}

fn overlay(target: &Path, layers: &[PathBuf], needs_mirror: bool) -> Result<()> {
    if !needs_mirror {
        match direct_overlay(target, layers) {
            Err(err)
                if err.downcast_ref::<rustix::io::Errno>() == Some(&rustix::io::Errno::INVAL) => {}
            result => return result,
        }
    }
    with_staging(|base| {
        let mut copies = Vec::new();
        for (index, layer) in layers.iter().enumerate() {
            let path = base.join(index.to_string());
            mirror(layer, &path)?;
            copies.push(path);
        }
        direct_overlay(target, &copies)
    })
}

fn whiteout(meta: &fs::Metadata) -> bool {
    meta.file_type().is_char_device() && meta.rdev() == 0
}

// Build the merged directory off the live path. Never descend through a module symlink.
fn populate(stock: &Path, dest: &Path, dirs: &[PathBuf]) -> Result<()> {
    let top = dirs.first().context("No source directory")?;
    let meta = fs::symlink_metadata(top)?;
    ensure!(meta.is_dir(), "Invalid source directory");
    let mut children = BTreeMap::<OsString, Vec<PathBuf>>::new();
    for dir in dirs {
        if dir.join(".replace").exists()
            || extattr::lgetxattr(dir, "trusted.overlay.opaque").is_ok_and(|v| v == b"y")
        {
            children.clear();
        }
        for entry in fs::read_dir(dir)? {
            let entry = entry?;
            let name = entry.file_name();
            if name == ".replace" {
                continue;
            }
            let path = entry.path();
            let attr = fs::symlink_metadata(&path)?;
            if whiteout(&attr) {
                children.remove(&name);
                continue;
            }
            let list = children.entry(name).or_default();
            if !attr.is_dir() || list.last().is_some_and(|p| !directory(p)) {
                list.clear();
            }
            list.push(path);
        }
    }
    for (name, paths) in children {
        let out = dest.join(name);
        let source = paths.last().context("Missing entry")?;
        let attr = fs::symlink_metadata(source)?;
        if attr.is_symlink() {
            unix::symlink(fs::read_link(source)?, &out)?;
            unix::lchown(&out, Some(attr.uid()), Some(attr.gid()))?;
            lsetfilecon(&out, &lgetfilecon(source)?)?;
        } else if attr.is_dir() {
            fs::create_dir(&out)?;
            ensure!(
                !source.starts_with(stock),
                "Refusing broad Magic Mount merge at {}: would remount unrelated directory {}",
                stock.display(),
                source.display()
            );
            populate(stock, &out, &paths)?;
        } else {
            ensure!(attr.is_file(), "Unsupported entry {}", source.display());
            fs::File::create(&out)?;
            mount_bind_recursive(source, &out)?;
        }
    }
    unix::chown(dest, Some(meta.uid()), Some(meta.gid()))?;
    fs::set_permissions(dest, meta.permissions())?;
    lsetfilecon(dest, &lgetfilecon(top)?)?;
    Ok(())
}

fn with_staging(build: impl FnOnce(&Path) -> Result<()>) -> Result<()> {
    let staging = tempfile::Builder::new()
        .prefix("mortis-mount-")
        .tempdir_in("/dev")?;
    let base = staging.path();
    mount(
        "tmpfs",
        base,
        "tmpfs",
        MountFlags::NODEV | MountFlags::NOSUID,
        c"mode=0700,size=64m",
    )?;
    // Detaching the staging tree must not propagate to the published bind mounts.
    let result = rustix::mount::mount_change(base, rustix::mount::MountPropagationFlags::PRIVATE)
        .map_err(anyhow::Error::from)
        .and_then(|()| build(base));
    if let Err(e) = unmount(base, UnmountFlags::DETACH) {
        warn!("Cannot detach mount staging: {e}");
        // Never let TempDir recursively remove a still-mounted tree.
        let _ = staging.keep();
    }
    result
}

fn merge_directory(target: &Path, layers: &[PathBuf]) -> Result<()> {
    with_staging(|base| {
        let mut dirs = vec![target.to_owned()];
        dirs.extend_from_slice(layers);
        populate(target, base, &dirs)?;
        mount_bind_recursive(base, target)?;
        Ok(())
    })
}

// Android init creates dev.mnt.* properties for directory mounts. Rebuilding a
// whole partition for a font file can exhaust the shared system_prop area.
fn magic(target: &Path, layers: &[PathBuf], mounted: &mut Vec<PathBuf>, root: bool) -> Result<()> {
    let mut children = BTreeMap::<OsString, Vec<PathBuf>>::new();
    let mut merge = false;
    for layer in layers {
        if extattr::lgetxattr(layer, "trusted.overlay.opaque").is_ok_and(|v| v == b"y") {
            merge = true;
            break;
        }
        for entry in fs::read_dir(layer)? {
            let entry = entry?;
            let name = entry.file_name();
            let dest = target.join(&name);
            let kind = entry.file_type()?;
            // installer.sh moves split partitions out of system and leaves a link.
            if root
                && target == Path::new("/system")
                && kind.is_symlink()
                && super::PARTITIONS
                    .iter()
                    .any(|p| name == *p && *p != "system")
                && fs::read_link(entry.path())? == Path::new("..").join(&name)
                && directory(&Path::new("/").join(&name))
            {
                continue;
            }
            if name == ".replace"
                || !(kind.is_dir() || kind.is_file())
                || !dest.symlink_metadata().is_ok_and(|m| m.file_type() == kind)
            {
                merge = true;
                break;
            }
            children.entry(name).or_default().push(entry.path());
        }
    }
    if merge {
        ensure!(
            !root,
            "Refusing to rebuild an entire partition with Magic Mount: {}",
            target.display()
        );
        merge_directory(target, layers)?;
        mounted.push(target.to_owned());
        return Ok(());
    }
    for (name, sources) in children {
        let dest = target.join(name);
        let last = sources.last().context("Missing mount source")?;
        if directory(last) {
            magic(&dest, &sources, mounted, false)?;
        } else {
            rustix::mount::mount_bind(last, &dest)?;
            mounted.push(dest);
        }
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    #[ignore = "requires a disposable Android emulator with mount privileges"]
    fn mixed_mount_in_temporary_directory() -> Result<()> {
        let root = tempfile::tempdir_in("/dev")?;
        let data = tempfile::tempdir_in("/data/local/tmp")?;
        let target = root.path().join("original");
        let ofs = data.path().join("overlay");
        let mm = data.path().join("magic");
        for path in [&target, &ofs, &mm] {
            fs::create_dir_all(path.join("etc"))?;
        }
        fs::write(target.join("base"), "original")?;
        fs::write(target.join("etc/old"), "old")?;
        fs::write(ofs.join("extra"), "ofs")?;
        fs::write(ofs.join("conflict"), "ofs")?;
        fs::write(mm.join("conflict"), "mm")?;
        fs::write(mm.join("etc/.replace"), "")?;
        fs::write(mm.join("etc/new"), "new")?;
        assert!(has_replace(&mm));
        assert!(!has_replace(&ofs));
        overlay(&target, std::slice::from_ref(&mm), true)?;
        let opaque = !target.join("etc/old").exists()
            && target.join("etc/new").exists()
            && !target.join("etc/.replace").exists();
        unmount(&target, UnmountFlags::DETACH)?;
        assert!(opaque);
        let mut plan = BTreeMap::new();
        plan.insert(
            target.to_str().unwrap(),
            Layers {
                overlay: vec![ofs.clone()],
                magic: vec![data.path().join("missing")],
                ..Layers::default()
            },
        );
        assert!(apply(&plan).is_err());
        assert!(!target.join("extra").exists());
        // MFGA replaces existing XML files but adds new fonts. Untouched directories
        // such as etc/selinux must not get their own bind mounts.
        let fonts = data.path().join("font-module");
        fs::create_dir_all(target.join("etc/selinux"))?;
        fs::create_dir_all(target.join("fonts"))?;
        fs::create_dir_all(fonts.join("etc"))?;
        fs::create_dir_all(fonts.join("fonts"))?;
        fs::write(fonts.join("etc/old"), "updated")?;
        fs::write(fonts.join("fonts/400.ttf"), "font")?;
        let mut points = Vec::new();
        magic(&target, std::slice::from_ref(&fonts), &mut points, true)?;
        let text = fs::read_to_string(target.join("etc/old"));
        let font = fs::read_to_string(target.join("fonts/400.ttf"));
        for point in points.iter().rev() {
            unmount(point, UnmountFlags::DETACH)?;
        }
        assert_eq!(points, [target.join("etc/old"), target.join("fonts")]);
        assert_eq!(text?, "updated");
        assert_eq!(font?, "font");
        fs::write(fonts.join("base"), "changed")?;
        fs::write(fonts.join("etc/new.xml"), "new")?;
        let unsafe_plan = BTreeMap::from([(
            target.to_str().unwrap(),
            Layers {
                magic: vec![fonts],
                ..Layers::default()
            },
        )]);
        let error = apply(&unsafe_plan).unwrap_err();
        assert!(format!("{error:#}").contains("Refusing broad"), "{error:#}");
        assert_eq!(fs::read_to_string(target.join("base"))?, "original");
        assert!(!target.join("etc/new.xml").exists());
        assert!(!fs::read_to_string("/proc/self/mountinfo")?.contains(target.to_str().unwrap()));
        let scheduled = plan.values_mut().next().unwrap();
        scheduled.magic.clear();
        let report = apply(&plan)?;
        assert_eq!(report["state"], "mounted");
        assert_eq!(report["ofs"][0], target.to_str().unwrap());
        assert_eq!(report["mm"], serde_json::json!([]));
        let mut mounted = Vec::new();
        let result = magic(&target, &[mm], &mut mounted, true);
        for point in &mounted {
            assert_ne!(point, &target);
        }
        if result.is_ok() {
            let values = ["base", "extra", "conflict", "etc/new"]
                .map(|file| fs::read_to_string(target.join(file)).ok());
            let removed = !target.join("etc/old").exists() && !target.join("etc/.replace").exists();
            for point in mounted.iter().rev() {
                unmount(point, UnmountFlags::DETACH)?;
            }
            unmount(&target, UnmountFlags::DETACH)?;
            assert_eq!(
                values,
                ["original", "ofs", "mm", "new"].map(|s| Some(s.to_owned()))
            );
            assert!(removed);
            assert!(target.join("etc/old").exists());
        } else {
            unmount(&target, UnmountFlags::DETACH)?;
        }
        result
    }
}

pub(super) fn apply(plan: &BTreeMap<&str, Layers>) -> Result<serde_json::Value> {
    if plan.is_empty() {
        return Ok(serde_json::json!({"state":"empty"}));
    }
    let mut overlay_parts = Vec::new();
    let mut magic_parts = Vec::new();
    let mut fallback_parts = Vec::new();
    let mountinfo = fs::read_to_string("/proc/self/mountinfo")?;
    let mut mounted = Vec::new();
    let result = plan.iter().try_for_each(|(part, layers)| -> Result<()> {
        let target = Path::new("/").join(part);
        let mut mm = Vec::new();
        if !layers.overlay.is_empty() {
            // A partition-wide overlay would mask existing nested mounts. Magic Mount
            // keeps untouched subtrees through recursive binds in this case.
            let has_children = mountinfo
                .lines()
                .filter_map(|line| line.split_whitespace().nth(4))
                .any(|path| Path::new(path) != target && Path::new(path).starts_with(&target));
            let attempt = if has_children {
                Err(anyhow::anyhow!("nested mounts on /{part}"))
            } else {
                overlay(&target, &layers.overlay, layers.mirror)
            };
            match attempt {
                Ok(()) => {
                    info!("OverlayFS: /{part}");
                    overlay_parts.push(*part);
                    mounted.push(target.clone());
                }
                Err(e) if !layers.strict || has_children => {
                    warn!("OverlayFS /{part}: {e}, falling back to Magic Mount");
                    fallback_parts.push(*part);
                    mm.extend_from_slice(&layers.overlay);
                }
                Err(e) => return Err(e.context(format!("OverlayFS /{part}"))),
            }
        }
        mm.extend_from_slice(&layers.magic);
        if !mm.is_empty() {
            magic(&target, &mm, &mut mounted, true)
                .with_context(|| format!("Magic Mount /{part}"))?;
            info!("Magic Mount: /{part}");
            magic_parts.push(*part);
        }
        Ok(())
    });
    if result.is_err() {
        for path in mounted.iter().rev() {
            if let Err(e) = unmount(path, UnmountFlags::DETACH) {
                warn!("Rollback {}: {e}", path.display());
            }
        }
    }
    result?;
    Ok(serde_json::json!({
        "state":"mounted", "ofs":overlay_parts, "mm":magic_parts, "fallback":fallback_parts
    }))
}
