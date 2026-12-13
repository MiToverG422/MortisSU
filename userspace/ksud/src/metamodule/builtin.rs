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
                || value == if id.is_some() { "inherit" } else { "hybrid" },
            "Invalid mode"
        );
        let path = config_path(id);
        let dir = path.parent().context("Invalid policy directory")?;
        fs::create_dir_all(dir)?;
        let mut file = tempfile::NamedTempFile::new_in(dir)?;
        file.write_all(value.as_bytes())?;
        file.as_file().sync_all()?;
        file.persist(path)?;
        return Ok(());
    }
    let mut rows = Vec::new();
    for (key, (name, _)) in entries {
        rows.push(json!({"id":key,"name":name,"mode":selection(Some(&key))?}));
    }
    println!(
        "{}",
        json!({"external":external,"mode":selection(None)?,"modules":rows,"report":super::current_report()})
    );
    Ok(())
}

pub(super) fn run() -> Result<serde_json::Value> {
    let default = selection(None)?;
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
    engine::apply(&plan).inspect_err(|e| warn!("Built-in mount failed: {e:#}"))
}
