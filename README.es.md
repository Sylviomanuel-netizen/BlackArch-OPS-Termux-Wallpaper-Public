![OPS-Terminal | BLACKARCH OPS](assets/termux-wallpaper-banner.png)

<h1 align="center">OPS-Terminal</h1>
<p align="center"><strong>BLACKARCH OPS | Investigación</strong></p>

<p align="center">
  <a href="https://blackarch.org/"><img alt="BlackArch" src="https://img.shields.io/badge/BlackArch-101015?style=for-the-badge&amp;logo=archlinux&amp;logoColor=E82127"></a>
  <a href="https://github.com/termux/termux-app"><img alt="Termux" src="https://img.shields.io/badge/Termux-101015?style=for-the-badge&amp;logo=gnubash&amp;logoColor=E82127"></a>
  <img alt="Android" src="https://img.shields.io/badge/Android-101015?style=for-the-badge&amp;logo=android&amp;logoColor=22D3EE">
  <img alt="Wallpaper nativo" src="https://img.shields.io/badge/Wallpaper_Nativo-101015?style=for-the-badge&amp;logoColor=22D3EE">
  <a href="LICENSE.md"><img alt="GPL 3.0 only" src="https://img.shields.io/badge/GPL--3.0--only-101015?style=for-the-badge&amp;logo=gnu&amp;logoColor=E82127"></a>
</p>

[English](README.md) · [Validación](docs/VALIDATION.md) · [Hoja de ruta](ROADMAP.md) · [Perfil de BLACKARCH OPS](https://github.com/Sylviomanuel-netizen)

Fork independiente basado en [Termux 0.118.3](https://github.com/termux/termux-app/releases/tag/v0.118.3), mantenido y firmado por BLACKARCH OPS. Esta es una versión no oficial. Los proyectos Termux y BlackArch Linux son independientes de BLACKARCH OPS.

El menú contextual permite elegir el fondo de la terminal, ajustar su visibilidad y retirarlo.

## 01 / Resumen del proyecto

| Campo | Detalles |
|:---|:---|
| Compilación de la función | H7, Termux Wallpaper 2.0 |
| Base upstream | Termux `0.118.3`, paquete `com.termux`. El código de versión de RC1 es `1002`, el de RC2 es `1003` y el de RC3 es `1004`. |
| Pruebas realizadas | Instalación limpia en Pixel 9 con GrapheneOS (ARM64) y en emulador Android 16 x86_64. Actualización RC1 → RC2 verificada en x86_64. El APK firmado de RC3 se instaló sobre RC2 y abrió en x86_64 con su SHA-256 verificado. |
| Versión preliminar | [Descarga RC3](https://github.com/Sylviomanuel-netizen/OPS-Terminal/releases/tag/v2.0.0-rc.3) |

## 02 / Controles del fondo

1. Mantén pulsada la terminal y elige **Set terminal wallpaper**.
2. Selecciona una imagen local y usa **Wallpaper visibility** para ajustar la visibilidad detrás del texto.
3. Para quitar el fondo guardado, usa **Remove terminal wallpaper**.

El fondo persistió al cerrar y volver a abrir Termux en el emulador. La app dibuja el fondo directamente en la terminal. [Detalle de las pruebas](docs/VALIDATION.md)

## 03 / Compatibilidad de instalación

El candidato usa el certificado de BLACKARCH OPS y el nombre de paquete `com.termux`. Android exige una firma compatible para actualizar una instalación existente. Los complementos que comparten la identidad de Termux también necesitan firmas compatibles. Haz un respaldo antes de planear la migración de una instalación existente. [Documentación upstream](README.upstream.md)

## 04 / Compilación y validación

El código usa JDK 11, Gradle Wrapper 7.2, Android SDK 30 y NDK `22.1.7171670`. El proyecto comprueba el SHA-256 de las descargas del bootstrap.

```bash
./gradlew :app:assembleRelease
```

El APK probado se firmó por separado con el certificado del proyecto. El [registro de validación](docs/VALIDATION.md) contiene los hashes, el alcance de las pruebas y las comprobaciones pendientes.

## 05 / Referencias y licencia

BLACKARCH OPS incorporó y probó los cambios de wallpaper H7 en noviembre y diciembre de 2026. El proyecto upstream mantiene Termux y su ecosistema de paquetes. [Termux upstream](https://github.com/termux/termux-app) · [README original](README.upstream.md) · [BlackArch Android](https://github.com/Sylviomanuel-netizen/BlackArch-Android)

El código de la app usa GPL-3.0-only con las excepciones de componentes documentadas upstream. [Avisos de licencia](LICENSE.md) · [Texto de la GPLv3](COPYING) · [Política de seguridad](SECURITY.md) · [Fuentes y licencias del bootstrap de RC2](docs/BOOTSTRAP-SOURCE-RC2.md)
