#!/system/bin/sh

base=/data/adb/mortissu/kpm
client="$base/kpatch"
[ -x "$client" ] && [ -n "$("$client" hello 2>/dev/null)" ] || exit 0

for marker in "$base"/autoload/*; do
    [ -f "$marker" ] || continue
    plugin="$base/plugins/${marker##*/}.kpm"
    [ -f "$plugin" ] || continue
    "$client" kpm load "$plugin"
done
