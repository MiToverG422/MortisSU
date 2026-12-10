<p align="center">
  <img src="mortissu.png" width="128" height="128" alt="MortisSU">
</p>

<h1 align="center">MortisSU</h1>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README_ES.md">Español</a> ·
  <a href="README_CN.md">简体中文</a> ·
  <a href="README_TW.md">繁體中文</a> ·
  <a href="README_JP.md">日本語</a> ·
  <strong>한국어</strong> ·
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

<p align="center">안드로이드 기기에서 사용되는 커널 기반 루팅 솔루션입니다.</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">토론 그룹</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">문제 신고</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## MortisSU에서 추가된 기능

- ARM64에서 KPM과 플러그인 관리 기능을 제공합니다. 설치 화면에서 커널 설정 따르기, 패치 적용, 패치 제거 중 하나를 선택할 수 있습니다. 지원되는 OTA 설치에도 이 옵션을 사용할 수 있습니다. AnyKernel 설치에서는 KPM 패치 단계를 건너뜁니다.
- 홈 화면에 커널 패치와 메타모듈, 사용 중인 Zygisk 구현의 버전을 표시합니다.

## 기능들

1. 커널 기반 `su` 및 루트 액세스 관리.
2. [metamodules](https://kernelsu.org/guide/metamodule.html) 기반 모듈 시스템: 플러그인 가능한 시스템리스 수정 인프라.
3. [App Profile](https://kernelsu.org/guide/app-profile.html): 루트 권한을 케이지에 가둡니다.

## 호환 상태

KernelSU는 공식적으로 안드로이드 GKI 2.0 디바이스(커널 5.10 이상)를 지원합니다. 오래된 커널(4.14 이상)도 사용할 수 있지만, 커널을 수동으로 빌드해야 합니다.

KernelSU는 WSA, ChromeOS, 컨테이너 기반 안드로이드 모두를 지원합니다.

현재 `arm64-v8a` 및 `x86_64` 아키텍처가 지원됩니다.

> [!CAUTION]
> 최신 커널 버전에는 KernelSU가 실패하고 `x86_64`에서 커널 패닉을 일으킬 수 있는 치명적인 변경 사항이 적용되었습니다! 자세한 내용은 웹사이트를 확인하세요!

## 사용 방법

- [설치 방법](https://kernelsu.org/guide/installation.html)
- [어떻게 빌드하나요?](https://kernelsu.org/guide/how-to-build.html)
- [KernelSU 웹사이트](https://kernelsu.org/)

## 번역

KernelSU 번역을 돕거나 기존 번역을 개선하려면 [Weblate](https://hosted.weblate.org/engage/kernelsu/)를 이용해 주세요. 매니저의 번역은 Weblate와 충돌할 수 있으므로 더 이상 허용되지 않습니다.

## 토론

- [ONextBox 채널 (@ONextBox)](https://t.me/ONextBox)
- [토론 그룹 (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [문제 신고](https://github.com/MiToverG422/MortisSU/issues)
- 텔레그램: [@KernelSU](https://t.me/KernelSU)
- [KowSU 채널 (@kowsu_build)](https://t.me/kowsu_build)

## 보안

KernelSU의 보안 취약점 보고에 대한 자세한 내용은 [SECURITY.md](/SECURITY.md)를 참조하세요.

## 저작권

- `kernel` 및 `uapi` 디렉터리 아래의 파일은 [GPL-2.0 전용](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html)입니다.
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## 크래딧

- MortisSU는 [KowSU](https://github.com/KOWX712/KernelSU)에서 직접 포크한 프로젝트이며 [KernelSU](https://github.com/tiann/KernelSU)의 Android 루트 시스템을 계승합니다.
- ARM64에서 KPM을 지원하기 위해 [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) 0.13.5-2의 소스 코드를 통합했으며, 업스트림의 [GPL-2.0](../manager/kpm/upstream/LICENSE) 라이선스를 유지합니다([소스 출처](../manager/kpm/SOURCE.txt)).
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/): KernelSU의 아이디어.
- [Magisk](https://github.com/topjohnwu/Magisk): 강력한 루팅 도구.
- [genuine](https://github.com/brevent/genuine/): apk v2 서명 유효성 검사.
- [Diamorphine](https://github.com/m0nad/Diamorphine): 일부 rootkit 스킬.
