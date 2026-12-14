![OPS-Terminal | BLACKARCH OPS](assets/termux-wallpaper-banner.png)

<h1 align="center">OPS-Terminal</h1>
<p align="center"><strong>BLACKARCH OPS | Research &amp; Investigation</strong></p>

<p align="center">
  <a href="https://blackarch.org/"><img alt="BlackArch" src="https://img.shields.io/badge/BlackArch-101015?style=for-the-badge&amp;logo=archlinux&amp;logoColor=E82127"></a>
  <a href="https://github.com/termux/termux-app"><img alt="Termux" src="https://img.shields.io/badge/Termux-101015?style=for-the-badge&amp;logo=gnubash&amp;logoColor=E82127"></a>
  <img alt="Android" src="https://img.shields.io/badge/Android-101015?style=for-the-badge&amp;logo=android&amp;logoColor=22D3EE">
  <img alt="Native wallpaper" src="https://img.shields.io/badge/Native_Wallpaper-101015?style=for-the-badge&amp;logoColor=22D3EE">
  <a href="LICENSE.md"><img alt="GPL 3.0 only" src="https://img.shields.io/badge/GPL--3.0--only-101015?style=for-the-badge&amp;logo=gnu&amp;logoColor=E82127"></a>
</p>

[Español](README.es.md) · [Validation](docs/VALIDATION.md) · [Roadmap](ROADMAP.md) · [BLACKARCH OPS profile](https://github.com/Sylviomanuel-netizen)

An independent fork based on [Termux 0.118.3](https://github.com/termux/termux-app/releases/tag/v0.118.3), maintained and signed by BLACKARCH OPS. This is an unofficial release. The Termux and BlackArch Linux projects are separate from BLACKARCH OPS.

Set, adjust, or remove the terminal wallpaper from the context menu.

## 01 / Project at a glance

| Field | Details |
|:---|:---|
| Feature build | H7, Termux Wallpaper 2.0 |
| Upstream base | Termux `0.118.3`, package `com.termux`. RC1 uses version code `1002`, RC2 uses `1003`, and RC3 uses `1004`. |
| Verified runtime | Clean install on Pixel 9 with GrapheneOS (ARM64) and Android 16 x86_64 emulator. RC1 → RC2 passed on x86_64. The signed RC3 APK was installed over RC2 and launched on x86_64 with its SHA-256 verified. |
| Pre-release | [Download RC3](https://github.com/Sylviomanuel-netizen/OPS-Terminal/releases/tag/v2.0.0-rc.3) |

## 02 / Wallpaper controls

1. Long-press inside the terminal and select **Set terminal wallpaper**.
2. Choose a local image and use **Wallpaper visibility** to adjust it behind the text.
3. Use **Remove terminal wallpaper** to clear the saved image.

The saved image was still visible after closing and reopening Termux on the clean emulator. The wallpaper renders directly in Termux. [Validation details](docs/VALIDATION.md)

## 03 / Installation compatibility

The candidate uses a BLACKARCH OPS signing certificate and the package name `com.termux`. An existing installation signed by a different distributor cannot be updated with this APK in place. Termux add-ons that share the app identity also require compatible signatures. Back up an existing Termux environment before planning any migration. [Upstream installation and troubleshooting](README.upstream.md)

## 04 / Build and validation

The source uses JDK 11, Gradle Wrapper 7.2, Android SDK 30 and NDK `22.1.7171670`. The app build pins the bootstrap downloads by SHA-256. Build the release variant with the Gradle wrapper.

```bash
./gradlew :app:assembleRelease
```

The tested APK was signed separately with the project certificate. See the [validation record](docs/VALIDATION.md) for the tested platforms, artifact digests and outstanding checks.

## 05 / References and license

BLACKARCH OPS added and tested the H7 wallpaper changes in November and December 2026. The Termux project maintains the upstream terminal and package ecosystem. Repository branding identifies the BLACKARCH OPS fork. [Termux upstream](https://github.com/termux/termux-app) · [Upstream README](README.upstream.md) · [BlackArch Android](https://github.com/Sylviomanuel-netizen/BlackArch-Android)

The app source is covered by GPL-3.0-only, with the component exceptions documented upstream. [License notices](LICENSE.md) · [GPLv3 text](COPYING) · [Security policy](SECURITY.md) · [RC2 bootstrap source and licenses](docs/BOOTSTRAP-SOURCE-RC2.md)
