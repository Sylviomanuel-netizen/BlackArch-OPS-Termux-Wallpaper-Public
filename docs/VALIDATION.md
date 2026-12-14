# Validation | Validación

| Environment | Test | Result |
|:---|:---|:---|
| Android 16 x86_64 emulator | Clean install | Passed. The bootstrap completed, PCRE2 was 10.49, and the wallpaper persisted after reopening Termux. |
| Android 16 x86_64 emulator | Update RC1 to RC2 | Passed. The app opened, the test file in the home directory was readable, and the wallpaper persisted. |
| Pixel 9 with GrapheneOS, ARM64 | Clean install in a test profile | Passed. The bootstrap completed and the shell reported aarch64 and PCRE2 10.49. App info showed version code 1003. The wallpaper persisted after reopening Termux. |

The RC2 build passed release assembly, release lint, and unit tests in CI. Its four embedded bootstrap archives matched the pinned inputs. An independent reproducible rebuild and runtime tests on ARMv7 and x86 remain unverified.

| Signed APK field | Value |
|:---|:---|
| File | `termux-wallpaper-2.0.0-rc.2.apk` |
| Package | `com.termux`, version `0.118.3`, version code `1003` |
| APK SHA-256 | `986bfbf3b87066fa9c951a6f71af410ed79b7556f4951de874be7311314648df` |
| Signing certificate SHA-256 | `b95e825700ca0243d180aa89b08f5f7c167b134e70a6a308baf1114e3097b4c1` |

En RC2 pasaron la instalación limpia en x86_64 y ARM64 y la actualización desde RC1 en x86_64. En el Pixel 9 se verificó el arranque inicial, PCRE2 10.49 y la persistencia del fondo al reabrir Termux.

[Bootstrap verification and source index / Verificación y fuentes del bootstrap](BOOTSTRAP-SOURCE-RC2.md)
