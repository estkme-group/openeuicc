PKG_NAME="{PKG_NAME}"

# Wait for boot completion before uninstalling.
nohup sh -c "
until [ \"\$(getprop sys.boot_completed)\" = \"1\" ]; do sleep 2; done
pm uninstall $PKG_NAME
" >/dev/null 2>&1 &
