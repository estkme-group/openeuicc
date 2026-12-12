source "$MODPATH/functions.sh"

APP_NAME="{APP_NAME}"
PKG_NAME="{PKG_NAME}"
TMP_FILE="$TMPDIR/$APP_NAME"

requires_api_level 30
if [ -d "/data/adb/ksu" ] || [ -d "/data/adb/ap" ]; then
  requires_kernel_su 11184 "v0.6.6+"
  requires_meta_module
fi

chmod u+x "$MODPATH/uninstall.sh"
cp "$MODPATH/system/system_ext/priv-app/$APP_NAME/$APP_NAME.apk" "$TMP_FILE"

pm install -r "$TMP_FILE"
rm -f "$TMP_FILE"

pm grant "$PKG_NAME" android.permission.READ_PHONE_STATE
