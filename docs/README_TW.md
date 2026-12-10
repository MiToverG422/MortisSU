<p align="center">
  <img src="mortissu.png" width="128" height="128" alt="MortisSU">
</p>

<h1 align="center">MortisSU</h1>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README_ES.md">Español</a> ·
  <a href="README_CN.md">简体中文</a> ·
  <strong>繁體中文</strong> ·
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

<p align="center">MortisSU 是一套基於核心的 Android Root 解決方案。</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">討論群組</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">問題回報</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## 分支特色

- 在 ARM64 上內建核心修補（KPM）與外掛管理。安裝頁可選擇「跟隨核心」「修補」或「撤銷修補」，適用於符合條件的 OTA 安裝。AnyKernel 安裝會略過 KPM 修補。
- 首頁顯示核心修補、元模組及目前 Zygisk 實作的版本。

## 特色功能

1. 以核心內 `su` 管理 Root 存取。
2. 以 [metamodules](https://kernelsu.org/zh_TW/guide/metamodule.html) 運作模組系統：可插拔的無系統修改基礎架構。
3. [App Profile](https://kernelsu.org/zh_TW/guide/app-profile.html)：使 Root 掌握的生殺大權受制於此。

## 相容事態

理論上採以 Android GKI 2.0 的裝置（核心版本 5.10+），皆受 KernelSU 支援；採以老舊核心版本（4.14+）的裝置在手動建置核心後，亦受支援。

另可在 WSA、ChromeOS 一類的容器式 Android 中運作。

目前支援 `arm64-v8a` 和 `x86_64` 架構。

> [!CAUTION]
> 最近的核心版本引入了一項破壞性更改，導致 KernelSU 在 `x86_64` 上執行失敗，甚至可能引發核心恐慌 (kernel panic)！請查看網站獲取更多資訊！

## 使用手冊

- [安裝教學](https://kernelsu.org/zh_TW/guide/installation.html)
- [如何建置 KernelSU？](https://kernelsu.org/zh_TW/guide/how-to-build.html)
- [KernelSU 官網](https://kernelsu.org/zh_TW/)

## 多語翻譯

欲要協助 KernelSU 邁向多語化，抑或改進翻譯品質，請前往 [Weblate](https://hosted.weblate.org/engage/kernelsu/) 進行翻譯。為避免與 Weblate 上的翻譯發生衝突，現已不再受理翻譯相關的管理工具 PR。

## 綜合討論

- [ONextBox 頻道 (@ONextBox)](https://t.me/ONextBox)
- [討論群組 (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [問題回報](https://github.com/MiToverG422/MortisSU/issues)
- Telegram：[@KernelSU](https://t.me/KernelSU)
- [KowSU 頻道 (@kowsu_build)](https://t.me/kowsu_build)

## 安全政策

欲要得知、回報 KernelSU 的安全性漏洞，請參閱 [SECURITY.md](/SECURITY.md)。

## 授權條款

- 位於 `kernel` 與 `uapi` 資料夾的檔案以[《GPL-2.0-only》](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html)規範。
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## 致謝名單

- MortisSU 直接衍生自 [KowSU](https://github.com/KOWX712/KernelSU)，承襲 [KernelSU](https://github.com/tiann/KernelSU) 的 Android Root 基礎功能。
- MortisSU 整合 [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) 0.13.5-2 原始碼，為 ARM64 提供 KPM 支援，並保留上游 [GPL-2.0](../manager/kpm/upstream/LICENSE) 授權。[查看原始碼來源](../manager/kpm/SOURCE.txt)。
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/)：KernelSU 的靈感來源。
- [Magisk](https://github.com/topjohnwu/Magisk)：強而有力的 Root 工具。
- [genuine](https://github.com/brevent/genuine/)：用於確效 Apk v2 簽章。
- [Diamorphine](https://github.com/m0nad/Diamorphine): 用於增進 Rootkit 技巧。
