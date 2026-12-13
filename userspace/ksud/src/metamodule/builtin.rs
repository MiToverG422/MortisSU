//! Built-in mount policy. Per-module overrides survive changes of the default and external ownership.
use crate::{
    defs,
    module::{self, ModuleType},
};
use anyhow::{Context, Result, ensure};
use log::{info, warn};
use serde_json::json;
use std::{
    collections::BTreeMap,
    fs,
    io::Write,
    path::{Path, PathBuf},
};
mod engine;

const PARTITIONS: [&str; 6] = ["system", "vendor", "product", "system_ext", "odm", "oem"];

fn config_path(id: Option<&str>) -> PathBuf {
    Path::new(defs::WORKING_DIR)
        .join("mount-policy")
        .join(id.unwrap_or("@default"))
}

pub fn forget(id: &str) {
    if module::validate_module_id(id).is_ok()
        && let Err(e) = fs::remove_file(config_path(Some(id)))
        && e.kind() != std::io::ErrorKind::NotFound
    {
        warn!("Failed to clear mount rule for {id}: {e}");
    }
}

fn selection(id: Option<&str>) -> Result<String> {
    match fs::read_to_string(config_path(id)) {
        Ok(value) => Ok(value),
        Err(err) if err.kind() == std::io::ErrorKind::NotFound => {
            Ok(if id.is_some() { "inherit" } else { "hybrid" }.to_owned())
        }
        Err(err) => Err(err.into()),
    }
}

fn directory(path: &Path) -> bool {
    path.symlink_metadata().is_ok_and(|m| m.is_dir())
}

// Before reboot, installation creates a live module.prop placeholder and stages the
// actual files in modules_update. Only the settings preview should inspect those files.
fn next_boot_path(live: &Path) -> PathBuf {
    if live.join(defs::UPDATE_FILE_NAME).exists()
        && let Some(id) = live.file_name()
    {
        let staged = Path::new(defs::MODULE_UPDATE_DIR).join(id);
        if directory(&staged) {
            return staged;
        }
    }
    live.to_owned()
}

fn sources(path: &Path) -> Vec<(&'static str, PathBuf)> {
    PARTITIONS
        .into_iter()
        .filter_map(|part| {
            let source = path.join(part);
            (directory(&source) && directory(&Path::new("/").join(part))).then_some((part, source))
        })
        .collect()
}

fn modules(kind: ModuleType) -> Result<BTreeMap<String, (String, PathBuf)>> {
    let mut entries = BTreeMap::new();
    let preview = kind == ModuleType::All;
    module::foreach_module(kind, |live| {
        if !directory(live) || live.join(defs::REMOVE_FILE_NAME).exists() {
            return Ok(());
        }
        let pending = preview.then(|| next_boot_path(live));
        let path = pending.as_deref().unwrap_or(live);
        if path.join("skip_mount").exists() || sources(path).is_empty() {
            return Ok(());
        }
        let Some(id) = path.file_name().and_then(|v| v.to_str()) else {
            return Ok(());
        };
        let Ok(props) = module::read_module_prop(path) else {
            return Ok(());
        };
        if module::validate_module_id(id).is_ok() && !super::is_metamodule(&props) {
            entries.insert(
                id.to_owned(),
                (
                    props.get("name").cloned().unwrap_or_else(|| id.to_owned()),
                    path.to_path_buf(),
                ),
            );
        }
        Ok(())
    })?;
    Ok(entries)
}

pub fn configure(id: Option<&str>, mode: Option<&str>) -> Result<()> {
    let external = super::get_metamodule_path().and_then(|live| {
        let source = next_boot_path(&live);
        if live.join(defs::REMOVE_FILE_NAME).exists()
            || live.join(defs::DISABLE_FILE_NAME).exists()
            || source.join(defs::DISABLE_FILE_NAME).exists()
            || !source.join(defs::METAMODULE_MOUNT_SCRIPT).is_file()
        {
            return None;
        }
        Some(live.file_name()?.to_string_lossy().into_owned())
    });
    let entries = modules(ModuleType::All)?;
    if let Some(value) = mode {
        ensure!(external.is_none(), "External metamodule controls mounting");
        if let Some(key) = id {
            ensure!(entries.contains_key(key), "Unknown module");
        }
        ensure!(
            matches!(value, "ofs" | "mm" | "off")
                || (id.is_none() && matches!(value, "hybrid" | "external"))
                || (id.is_some() && value == "inherit"),
            "Invalid mode"
        );
        save_policy(&config_path(id), value)?;
        return Ok(());
    }
    let mut rows = Vec::new();
    for (key, (name, path)) in entries {
        let enabled = !Path::new(defs::MODULE_DIR)
            .join(&key)
            .join(defs::DISABLE_FILE_NAME)
            .exists()
            && !path.join(defs::DISABLE_FILE_NAME).exists();
        rows.push(json!({"id":key,"name":name,"mode":selection(Some(&key))?,"enabled":enabled}));
    }
    println!(
        "{}",
        json!({"external":external,"mode":selection(None)?,"modules":rows,"report":super::current_report()})
    );
    Ok(())
}

fn pending_boot() -> PathBuf {
    Path::new(defs::WORKING_DIR).join("builtin-mount.pending")
}

fn save_policy(path: &Path, value: &str) -> Result<()> {
    let dir = path.parent().context("Invalid policy directory")?;
    fs::create_dir_all(dir)?;
    let mut file = tempfile::NamedTempFile::new_in(dir)?;
    file.write_all(value.as_bytes())?;
    file.as_file().sync_all()?;
    file.persist(path)?;
    fs::File::open(dir)?.sync_all()?;
    Ok(())
}

fn check_marker(marker: &Path, policy: &Path, boot: &str, completed: bool) -> Result<()> {
    let previous = match fs::read(marker) {
        Ok(bytes) => bytes,
        Err(e) if e.kind() == std::io::ErrorKind::NotFound => return Ok(()),
        Err(e) => return Err(e.into()),
    };
    if previous != boot.as_bytes() || previous.is_empty() {
        // A rescue boot must not silently re-arm a broken mount plan.
        save_policy(policy, "off")?;
        fs::remove_file(marker)?;
        anyhow::bail!(
            "Previous boot incomplete. Built-in mounting disabled until manually re-enabled"
        );
    }
    ensure!(completed, "Mount plan already started this boot");
    fs::remove_file(marker)?;
    Ok(())
}

fn check_boot(completed: bool) -> Result<String> {
    let boot = fs::read_to_string(super::BOOT_ID)?;
    ensure!(!boot.trim().is_empty(), "Missing boot ID");
    check_marker(&pending_boot(), &config_path(None), &boot, completed)?;
    Ok(boot)
}

pub fn boot_completed() {
    if let Err(e) = check_boot(true) {
        warn!("Mount boot protection: {e:#}");
    }
}

#[test]
fn boot_protection() -> Result<()> {
    let dir = tempfile::tempdir_in("/data/local/tmp")?;
    let marker = dir.path().join("pending");
    let policy = dir.path().join("@default");
    save_policy(&policy, "mm")?;
    fs::write(&marker, "current")?;
    assert!(check_marker(&marker, &policy, "current", false).is_err());
    check_marker(&marker, &policy, "current", true)?;
    assert!(!marker.exists());
    assert_eq!(fs::read_to_string(&policy)?, "mm");
    for (old, completed) in [("old", false), ("", true)] {
        save_policy(&policy, "hybrid")?;
        fs::write(&marker, old)?;
        assert!(check_marker(&marker, &policy, "rescue", completed).is_err());
        check_marker(&marker, &policy, "rescue", true)?;
        check_marker(&marker, &policy, "next", false)?;
        assert_eq!(fs::read_to_string(&policy)?, "off");
    }
    Ok(())
}

pub(super) fn run() -> Result<serde_json::Value> {
    let boot = check_boot(false)?;
    let default = selection(None)?;
    // An available external mount script already took priority in exec_mount_script.
    // Explicit external mode must never fall back to an internal engine.
    if default == "external" {
        return Ok(json!({"state":"external_missing"}));
    }
    if default == "off" {
        return Ok(json!({"state":"off"}));
    }
    let mut plan = BTreeMap::<_, engine::Layers>::new();
    for (id, (_, path)) in modules(ModuleType::Active)? {
        let rule = selection(Some(&id))?;
        let mode = if rule == "inherit" {
            default.as_str()
        } else {
            &rule
        };
        if mode == "off" {
            continue;
        }
        let roots = sources(&path);
        let replace = roots.iter().any(|(_, p)| engine::has_replace(p));
        info!("Mount {id}: {mode}");
        for (part, source) in roots {
            let layers = plan.entry(part).or_default();
            match mode {
                "mm" => layers.magic.push(source),
                "hybrid" if replace => layers.magic.push(source),
                "hybrid" | "ofs" => {
                    layers.overlay.push(source);
                    layers.strict |= mode == "ofs";
                    layers.mirror |= replace;
                }
                _ => anyhow::bail!("Invalid policy for {id}"),
            }
        }
    }
    // A late load has no future boot-completed callback. Only arm during startup.
    if !plan.is_empty() && crate::utils::getprop("sys.boot_completed").as_deref() != Some("1") {
        let mut marker = fs::File::create_new(pending_boot())
            .context("Built-in mounting skipped: previous boot incomplete or marker unavailable")?;
        marker.write_all(boot.as_bytes())?;
        marker.sync_all()?;
    }
    engine::apply(&plan).inspect_err(|e| warn!("Built-in mount failed: {e:#}"))
}
