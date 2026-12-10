<p align="center">
  <img src="mortissu.png" width="128" height="128" alt="MortisSU">
</p>

<h1 align="center">MortisSU</h1>

<p align="center">
  <a href="README.md">English</a> ·
  <strong>Español</strong> ·
  <a href="README_CN.md">简体中文</a> ·
  <a href="README_TW.md">繁體中文</a> ·
  <a href="README_JP.md">日本語</a> ·
  <a href="README_KR.md">한국어</a> ·
  <a href="README_PL.md">Polski</a> ·
  <a href="README_PT-BR.md">Português (Brasil)</a> ·
  <a href="README_TR.md">Türkçe</a> ·
  <a href="README_RU.md">Русский</a> ·
  <a href="README_VI.md">Tiếng Việt</a> ·
  <a href="README_ID.md">Indonesia</a> ·
  <a href="README_IW.md">עברית</a> ·
  <a href="README_IN.md">हिंदी</a> ·
  <a href="README_IT.md">Italiano</a>
</p>

<p align="center">Una solución root basada en el kernel para dispositivos Android.</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">Grupo de discusión</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">Informar de un problema</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## Funciones de MortisSU

- Incluye KPM y un gestor de complementos en ARM64. En la pantalla de instalación puedes seguir la configuración del kernel, aplicar el parche o deshacerlo, también en instalaciones OTA compatibles. Las instalaciones con AnyKernel omiten el parche de KPM.
- La pantalla de inicio muestra las versiones del parche del kernel, del metamódulo y de la implementación de Zygisk.

## Características

1. Binario `su` basado en el kernel y gestión de acceso root.
2. Sistema de módulos basado en [metamodules](https://kernelsu.org/guide/metamodule.html): Infraestructura conectable para modificaciones sin sistema.

## Estado de compatibilidad

**KernelSU** soporta de forma oficial dispositivos Android con **GKI 2.0** (a partir de la versión **5.10** del kernel). Los kernels antiguos (a partir de la versión **4.14**) también son compatibles, pero necesitas compilarlos por tu cuenta.

Con esto, WSA, ChromeOS y Android basado en contenedores están todos compatibles.

Actualmente, se soportan las arquitecturas `arm64-v8a` y `x86_64`.

> [!CAUTION]
> ¡Las versiones recientes del kernel han implementado un cambio que rompe la compatibilidad, causando que KernelSU falle y potencialmente provoque un kernel panic en `x86_64`! ¡Consulta el sitio web para más información!

## Uso

- [¿Cómo instalarlo?](https://kernelsu.org/guide/installation.html)
- [¿Cómo compilarlo?](https://kernelsu.org/guide/how-to-build.html)
- [Sitio web de KernelSU](https://kernelsu.org/)

## Traducción

Para ayudar a traducir KernelSU o mejorar las traducciones existentes, utilice [Weblate](https://hosted.weblate.org/engage/kernelsu/). Ya no se aceptan PR de la traducción de Manager porque entrará en conflicto con Weblate.

## Discusión

- [Canal de ONextBox (@ONextBox)](https://t.me/ONextBox)
- [Grupo de discusión (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [Informar de un problema](https://github.com/MiToverG422/MortisSU/issues)
- Telegram: [@KernelSU](https://t.me/KernelSU)
- [Canal de KowSU (@kowsu_build)](https://t.me/kowsu_build)

## Seguridad

Para obtener información sobre cómo informar vulnerabilidades de seguridad en KernelSU, consulte [SECURITY.md](/SECURITY.md).

##  Licencia

- Los archivos bajo el directorio `kernel` y `uapi` están licenciados bajo [GPL-2-only](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html).
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## Créditos

- MortisSU es una bifurcación directa de [KowSU](https://github.com/KOWX712/KernelSU) y hereda de [KernelSU](https://github.com/tiann/KernelSU) la infraestructura de acceso root en Android.
- MortisSU integra el código fuente de [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) 0.13.5-2 para ofrecer compatibilidad con KPM en ARM64 y conserva la licencia [GPL-2.0](../manager/kpm/upstream/LICENSE) del proyecto original. [Detalles del código fuente](../manager/kpm/SOURCE.txt).
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/): la idea de KernelSU.
- [Magisk](https://github.com/topjohnwu/Magisk): la poderosa herramienta root.
- [genuine](https://github.com/brevent/genuine/): validación de firma apk v2.
- [Diamorphine](https://github.com/m0nad/Diamorphine): algunas habilidades de rootkit.
