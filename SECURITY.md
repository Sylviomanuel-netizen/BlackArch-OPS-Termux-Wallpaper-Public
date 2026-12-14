# Security policy | Política de seguridad

## 01 / Scope | Alcance

This policy covers the BLACKARCH OPS H7 wallpaper code, the APKs signed by the project, and the release build process. Report upstream Termux issues to the upstream maintainers.

Esta política cubre el código H7 del wallpaper, los APK firmados por BLACKARCH OPS y el proceso de compilación de la release. Reporta los problemas del código original al proyecto Termux.

## 02 / Reporting | Reporte

Use **Security → Report a vulnerability** if private reporting is available. Include the APK SHA-256, version, Android version, ABI and the observed behavior. If that channel is unavailable, request a private channel from the maintainer through a repository issue with a general description.

Usa **Security → Report a vulnerability** si el reporte privado está disponible. Incluye el SHA-256 del APK, la versión, la versión de Android, la ABI y el comportamiento observado. Si falta ese canal, pide al mantenedor un medio privado con una descripción general en un issue.

## 03 / Artifact verification | Verificación

Compare the APK hash and signing certificate with the published digests for this build. Keep signing material and device backups private. [H7 validation record](docs/VALIDATION.md)

Compara el hash y el certificado del APK con los valores publicados para esta compilación. Mantén privadas las claves de firma y las copias del dispositivo. [Registro de validación H7](docs/VALIDATION.md)
