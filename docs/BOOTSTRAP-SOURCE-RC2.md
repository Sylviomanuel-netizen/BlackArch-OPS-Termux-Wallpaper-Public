# H7 RC2 source and verification / Fuentes y verificación de H7 RC2

RC2 is based on Termux 0.118.3. The Android package is `com.termux` with version code `1003`. The application and build files in this public source snapshot match the files used for the RC2 build. Historical build commit `e204bfae4b33845f11750cab31f5a0c658149c68`. [Build configuration](../app/build.gradle)

| Verification | Result |
|---|---|
| Release assembly, release lint and unit tests | Passed in CI |
| Unsigned APK SHA-256 | `bacb7ef4862563200626bf08b0e78a93770ff50eceb99d1012fc49436975fa9a` |
| Embedded bootstrap | `bootstrap-2026.12.13-r1+apt.android-7` |
| Clean install on Android 16 x86_64 | Passed in an isolated emulator. The interactive shell reported PCRE2 `10.49`, and the wallpaper survived exiting and reopening Termux. |
| RC1 → RC2 upgrade on Android 16 x86_64 | Passed in an isolated emulator. RC2 opened after the in-place update, the RC1 test file was readable, and the wallpaper remained visible. |
| Clean install on ARM64 | Passed in the test profile of a Pixel 9 running GrapheneOS. App info showed version code `1003`. The bootstrap completed, the shell reported `aarch64` and PCRE2 `10.49`, and the wallpaper remained visible after reopening Termux. |
| Release signing | Signed locally with the RC1 certificate. The local lab script verified the signed APK against its SHA-256 manifest before testing. |

## Distribution status / Estado de distribución

The [RC2 pre-release](https://github.com/Sylviomanuel-netizen/BlackArch-OPS-Termux-Wallpaper-Public/releases/tag/v2.0.0-rc.2) contains the signed APK and its manifest. The APK SHA-256 is `986bfbf3b87066fa9c951a6f71af410ed79b7556f4951de874be7311314648df`.

RC2 pasó la instalación limpia y la actualización desde RC1 en un emulador Android 16 x86_64. También pasó la instalación limpia en el perfil de prueba de un Pixel 9 con GrapheneOS (ARM64). Se verificó la disponibilidad de las fuentes externas de las 79 recetas del bootstrap.

## Bootstrap source

The four ZIP payloads embedded in the verified APK match their upstream SHA-256 values byte for byte. Each has the same 83 installed packages at the same versions, including PCRE2 10.49. The table maps every package to the pinned Termux recipe whose version matches the package database. Recipe directories contain Termux patches and local source files. Their `build.sh` files specify external source locations and checksums where applicable. The recipe and version audit covers all packages. The audit verified 103 downloads by SHA-256, fetched the pinned dpkg and SELinux trees, and checked the 59 Android patches listed in the NDK source manifest. Five recipes use files from the pinned Termux tree. An independent reproducible rebuild remains unverified. [Upstream bootstraps](https://github.com/termux/termux-packages/releases/tag/bootstrap-2026.12.13-r1%2Bapt.android-7) · [Pinned Termux package source](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f) · [Bootstrap generation script](https://github.com/termux/termux-packages/blob/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/scripts/generate-bootstraps.sh)

| Android ABI | Embedded ZIP SHA-256 |
|---|---|
| `arm64-v8a` | `0a8e54d74183e906585d81e00fb12366b0ded42deb1ff19d43ca3250cb5d1639` |
| `armeabi-v7a` | `eb4a2297e43b8985d474a46e3eaf8300ad563aa8f0c6b9e4b3619510b11677a7` |
| `x86` | `4a8c673edf316b2aa9bb41ae2d6d2f367737077576a63755d1fba1688e56f788` |
| `x86_64` | `bc203962f5e4ce5d2874ad4ec8cbec645b1de46fd2c6d638e6cfa4384edde51b` |

## Additional source locations / Fuentes adicionales

- [nano 9.3 (GNU mirror)](https://ftp.gnu.org/gnu/nano/nano-9.3.tar.xz), [dialog 1.3-20260721](https://invisible-mirror.net/archives/dialog/dialog-1.3-20260721.tgz), and [libtirpc 1.3.8](https://downloads.sourceforge.net/project/libtirpc/libtirpc/1.3.8/libtirpc-1.3.8.tar.bz2). The downloaded bytes at these alternate URLs matched the respective recipe hashes.
- [dpkg source](https://salsa.debian.org/dpkg-team/dpkg/-/tree/b2f9600ead232a2dd3c27f8b52807a9ca5854d17) and [Android SELinux source](https://android.googlesource.com/platform/external/selinux/+/1cbcdf624c248c66cd6153311d3e681ba1f9ff2a).
- [NDK r30](https://github.com/android/ndk/wiki/Changelog-r30), [LLVM libc++ sources](https://github.com/llvm/llvm-project/tree/2d287f51eff2a5fbf84458a33f7fb2493cf67965/libcxx), and [Android toolchain patches](https://android.googlesource.com/toolchain/llvm_android/+/9e20ac0b949feedcfe3da791189310f6ebcbc7a8/patches/).
- Bash 5.3 and Readline 8.3 patches are enumerated with hashes in their pinned build recipes in the package table below.

## Android validation after signing

On a disposable ARM64 Android installation, install the signed RC2 APK as a fresh install. Start Termux, run `dpkg-query -W pcre2` inside the app, and verify PCRE2 10.49, Bash and wallpaper persistence.

On a separate disposable installation, install RC1 and create a file in `$HOME`. Install RC2 as an update using the same signing certificate and verify that the home file and wallpaper persist. Termux preserves the existing `$PREFIX` on APK upgrades. If that prefix has an older PCRE2, update its installed packages separately using the normal Termux package upgrade procedure. [Bootstrap installer](../app/src/main/java/com/termux/app/TermuxInstaller.java) · [Termux package updates](https://github.com/termux/termux-packages/wiki/Termux-execution-environment)

## Resumen en español

La compilación de release, el lint y las pruebas unitarias pasaron en CI. RC2 se firmó con el certificado de RC1 y sus cuatro bootstraps incluyen PCRE2 10.49. Pasaron las instalaciones limpias en el Pixel 9 con GrapheneOS (ARM64) y en el emulador Android 16 (x86_64). La actualización de RC1 a RC2 en x86_64 conservó el archivo de prueba y el fondo.

Al actualizar el APK, Termux conserva el entorno de paquetes existente. La actualización de esos paquetes se verifica por separado. Queda pendiente una recompilación reproducible independiente.

## Package inventory / Inventario de paquetes

| Package | Installed version | Pinned source |
|---|---|---|
| `apt` | `2.8.4` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/apt) |
| `attr` | `2.6.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/attr) |
| `bash` | `5.3.20` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/bash) |
| `bzip2` | `1.0.8-8` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libbz2) · [Subpackage definition](https://github.com/termux/termux-packages/blob/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libbz2/bzip2.subpackage.sh) |
| `ca-certificates` | `1:2026.12.03` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/ca-certificates) |
| `command-not-found` | `3.5.0-23` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/command-not-found) |
| `coreutils` | `9.12` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/coreutils) |
| `curl` | `8.24.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libcurl) · [Subpackage definition](https://github.com/termux/termux-packages/blob/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libcurl/curl.subpackage.sh) |
| `dash` | `0.5.13.6` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/dash) |
| `debianutils` | `5.24` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/debianutils) |
| `dialog` | `1.3-20260721-0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/dialog) |
| `diffutils` | `3.12-2` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/diffutils) |
| `dos2unix` | `7.5.8` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/dos2unix) |
| `dpkg` | `1.22.6-5` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/dpkg) |
| `ed` | `1.22.6` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/ed) |
| `findutils` | `4.11.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/findutils) |
| `gawk` | `5.4.2` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/gawk) |
| `gpgv` | `2.5.25` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/gnupg) · [Subpackage definition](https://github.com/termux/termux-packages/blob/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/gnupg/gpgv.subpackage.sh) |
| `grep` | `3.12-3` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/grep) |
| `gzip` | `1.15` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/gzip) |
| `inetutils` | `2.8-1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/inetutils) |
| `less` | `710` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/less) |
| `libacl` | `2.4.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libacl) |
| `libandroid-glob` | `0.6-3` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libandroid-glob) |
| `libandroid-posix-semaphore` | `0.1-4` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libandroid-posix-semaphore) |
| `libandroid-selinux` | `14.0.0.11-2` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libandroid-selinux) |
| `libandroid-support` | `29-1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libandroid-support) |
| `libassuan` | `3.0.2-1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libassuan) |
| `libbz2` | `1.0.8-8` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libbz2) |
| `libc++` | `30` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libc++) |
| `libcap-ng` | `2:1.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libcap-ng) |
| `libcurl` | `8.24.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libcurl) |
| `libevent` | `2.1.13` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libevent) |
| `libffi` | `3.8.3` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libffi) |
| `libgcrypt` | `1.12.5` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libgcrypt) |
| `libgmp` | `6.3.0-2` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libgmp) |
| `libgnutls` | `3.8.14` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libgnutls) |
| `libgpg-error` | `1.61` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libgpg-error) |
| `libiconv` | `1.19.1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libiconv) |
| `libidn2` | `2.3.8-1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libidn2) |
| `liblz4` | `1.11.1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/liblz4) |
| `liblzma` | `5.8.5` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/liblzma) |
| `libmagic` | `5.48-3` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libmagic) |
| `libmd` | `1.3.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libmd) |
| `libmpfr` | `4.2.2` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libmpfr) |
| `libnettle` | `4.0+really3.10.2` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libnettle) |
| `libnghttp2` | `1.71.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libnghttp2) |
| `libnghttp3` | `1.19.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libnghttp3) |
| `libngtcp2` | `1.26.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libngtcp2) |
| `libnpth` | `1.8` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libnpth) |
| `libsmartcols` | `2.42.4` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/util-linux) · [Subpackage definition](https://github.com/termux/termux-packages/blob/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/util-linux/libsmartcols.subpackage.sh) |
| `libssh2` | `1.11.1-2` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libssh2) |
| `libtasn1` | `4.21.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libtasn1) |
| `libtirpc` | `1.3.8` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libtirpc) |
| `libunbound` | `1.26.3` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libunbound) |
| `libunistring` | `1.5` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/libunistring) |
| `lsof` | `4.99.7` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/lsof) |
| `nano` | `9.3` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/nano) |
| `ncurses` | `6.6.20260307+really6.5.20250830` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/ncurses) |
| `net-tools` | `2.10.0-2` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/net-tools) |
| `openssl` | `1:3.6.5` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/openssl) |
| `p11-kit` | `0.26.6` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/p11-kit) |
| `patch` | `2.8.1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/patch) |
| `pcre2` | `10.49` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/pcre2) |
| `procps` | `4.0.7-2` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/procps) |
| `psmisc` | `23.7-1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/psmisc) |
| `readline` | `8.3.6` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/readline) |
| `resolv-conf` | `1.3-1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/resolv-conf) |
| `sed` | `4.10` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/sed) |
| `tar` | `1.35-3` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/tar) |
| `termux-am` | `0.8.1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/termux-am) |
| `termux-am-socket` | `1.5.0-1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/termux-am-socket) |
| `termux-core` | `0.4.0-1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/termux-core) |
| `termux-exec` | `1:2.5.0-1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/termux-exec) |
| `termux-keyring` | `3.15` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/termux-keyring) |
| `termux-licenses` | `2.2` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/termux-licenses) |
| `termux-tools` | `1.46.0+really1.45.0-1` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/termux-tools) |
| `unzip` | `6.0-11` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/unzip) |
| `util-linux` | `2.42.4` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/util-linux) |
| `xxhash` | `0.8.4` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/xxhash) |
| `xz-utils` | `5.8.5` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/liblzma) · [Subpackage definition](https://github.com/termux/termux-packages/blob/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/liblzma/xz-utils.subpackage.sh) |
| `zlib` | `1.4` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/zlib) |
| `zstd` | `1.6.0` | [Recipe and patches](https://github.com/termux/termux-packages/tree/1e6ed3cb18671944a9fc546e1f0febb84a0a848f/packages/zstd) |
