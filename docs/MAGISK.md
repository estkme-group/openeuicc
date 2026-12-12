# OpenEUICC Magisk Module FAQ

The keywords **MUST**, **MUST NOT**, **REQUIRED**, **SHALL**, **SHALL NOT**, **SHOULD**, **SHOULD NOT**,
**RECOMMENDED**, **MAY**, and **OPTIONAL** in this document are to be interpreted as described in
[RFC 2119](https://www.rfc-editor.org/rfc/rfc2119).

## What does the module install?

The OpenEUICC Magisk module installs OpenEUICC as a privileged system app and grants the
`android.permission.READ_PHONE_STATE` permission **REQUIRED** for system-level eSIM integration.

The module **REQUIRES** Android 11 or later (API level 30 or higher).

## How do I download and install the module?

1. Download the latest module from <https://openeuicc.com/magisk/latest.zip>.
2. Open Magisk and open the <q>**Modules**</q> page.
3. Tap <q>**Install from storage**</q> and select the downloaded ZIP file.
4. Reboot when installation finishes.

Before reporting a problem, you **SHOULD** verify that you downloaded the module for the same device and that the module
manager and Android system are up to date.

## What does each root manager require?

The module **REQUIRES** Android 11 (API level 30) or later.

- **[Magisk]** \
  v20.4 or later is **REQUIRED**.
- **[KernelSU] and [APatch]** \
  The reported KernelSU version **MUST** be v0.6.6 (version code: 11184) or later. \
  Starting with v3.0.0 (version code: 32179), an enabled MetaModule is also **REQUIRED**.

If a requirement is not met, installation stops and the module manager opens this FAQ.
Read the reported error, update the affected component, or install and enable a MetaModule when required, then retry.

[Magisk]: https://github.com/topjohnwu/magisk#readme
[KernelSU]: https://github.com/tiann/KernelSU#readme
[APatch]: https://github.com/bmax121/APatch#readme

## The app crashes or does not appear after reboot

Reboot the device and check the following:

- The module is still enabled in the module manager.
- The OpenEUICC package was installed successfully.
- The module manager no longer reports a disabled or failed module.

If the problem continues, collect a logcat showing the crash before reporting it.
Do not send a screenshot of the module log alone if the Android app crash is not visible in that output.

## How do I report a crash or installation problem?

Open an issue at <https://gitea.angry.im/PeterCxy/OpenEUICC/issues>.

Include:

- The OpenEUICC module and app versions.
- The module manager (e.g: KernelSU, APatch or Magisk) and its version.
- Android version and API level.
- Device Brand, Device Codename and firmware name.
- Steps to reproduce the problem.
- Relevant logcat output and the exact installation or runtime error.

## How do I remove the module?

Disable or uninstall the module in the module manager and reboot.

The module uninstallation script waits for the device to finish booting, then removes the OpenEUICC package.
