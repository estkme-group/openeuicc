#!/usr/bin/env bash
requires_api_level() {
  local MIN_API="${1:-}"
  local MAX_API="${2:-}"
  if [ "$API" -lt "$MIN_API" ]; then
    abort "! Your system API of $API is less than the minimum api of $MIN_API !"
  fi
  if [ -n "$MAX_API" ] && [ "$API" -gt "$MAX_API" ]; then
    abort "! Your system API of $API is greater than the maximum api of $MAX_API !"
  fi
}

requires_kernel_su() {
  local MIN_CODE="${1:-}"
  local VERSION="${2:-}"
  [ "$KSU_VER_CODE" -lt "$MIN_CODE" ] || return 0
  abort "! Please install KernelSU $VERSION !"
}

requires_meta_module() {
  # KernelSU version code >= 32179 (v3.0.0)
  [ "$KSU_VER_CODE" -ge 32179 ] || return 0
  local PROP MOD_DIR DISABLED
  for PROP in /data/adb/modules/*/module.prop; do
    [ -f "$PROP" ] || continue
    if grep -qE "^metamodule=(1|true)$" "$PROP"; then
      MOD_DIR=$(dirname "$PROP")
      [ -f "$MOD_DIR/disable" ] || return 0
      DISABLED=true
    fi
  done
  if [ "$DISABLED" = true ]; then
    ui_print "! Please enable metamodule and restart installation !"
  else
    ui_print "! Please install metamodule and restart installation !"
  fi
  ui_print "! The OpenEUICC in Magisk Module FAQ page will open in 10 seconds. !"
  sleep 10
  am start -a android.intent.action.VIEW -d "{SUPPORT_URL}" >/dev/null 2>&1
  abort "! Aborting !"
}
