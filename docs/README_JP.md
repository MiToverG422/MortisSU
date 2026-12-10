<p align="center">
  <img src="mortissu.png" width="128" height="128" alt="MortisSU">
</p>

<h1 align="center">MortisSU</h1>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README_ES.md">Español</a> ·
  <a href="README_CN.md">简体中文</a> ·
  <a href="README_TW.md">繁體中文</a> ·
  <strong>日本語</strong> ·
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

<p align="center">Android におけるカーネルベースの root ソリューションです。</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">ディスカッショングループ</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">問題を報告</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## MortisSU 独自の機能

- ARM64 で KPM を内蔵し、プラグインを管理できます。インストール画面では、カーネルに従う、パッチを適用する、パッチを解除する、のいずれかを選べます。対応する OTA インストールでも選べます。AnyKernel のインストールでは KPM のパッチ処理を省略します。
- ホーム画面に、カーネルパッチ、メタモジュール、使用中の Zygisk 実装のバージョンを表示します。

## 特徴

1. カーネルベースの `su` と権限管理。
2. [metamodules](https://kernelsu.org/ja_JP/guide/metamodule.html) に基づくモジュールシステム: プラグイン可能なシステムレス変更インフラストラクチャ。
3. [アプリのプロファイル](https://kernelsu.org/guide/app-profile.html): root の権限をケージ内に閉じ込めます。

## 対応状況

KernelSU は GKI 2.0 デバイス（カーネルバージョン 5.10 以上）を公式にサポートしています。古いカーネル（4.14以上）とも互換性がありますが、自分でカーネルをビルドする必要があります。

WSA 、ChromeOS とコンテナ上で動作する Android でも KernelSU を統合して動かせます。

現在、`arm64-v8a` および `x86_64` アーキテクチャがサポートされています。

> [!CAUTION]
> 最近のカーネルバージョンでは、KernelSU が機能しなくなり、`x86_64` 上でカーネルパニックを引き起こす可能性のある破壊的な変更が実装されています！詳細についてはウェブサイトを確認してください！

## 使用方法

- [インストール方法はこちら](https://kernelsu.org/ja_JP/guide/installation.html)
- [ビルド方法はこちら](https://kernelsu.org/guide/how-to-build.html)
- [KernelSU のサイト](https://kernelsu.org/ja_JP/)

## 翻訳

KernelSU をあなたの言語に翻訳するか、既存の翻訳を改善するには、[Weblate](https://hosted.weblate.org/engage/kernelsu/) を使用してください。Manager翻訳した PR は、Weblate と競合するため受け入れられなくなりました。

## ディスカッション

- [ONextBox チャンネル (@ONextBox)](https://t.me/ONextBox)
- [ディスカッショングループ (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [問題を報告](https://github.com/MiToverG422/MortisSU/issues)
- Telegram: [@KernelSU](https://t.me/KernelSU)
- [KowSU チャンネル (@kowsu_build)](https://t.me/kowsu_build)

## ライセンス

- `kernel` と `uapi` ディレクトリの下にあるすべてのファイル： [GPL-2-only](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html)。
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## クレジット

- MortisSU は [KowSU](https://github.com/KOWX712/KernelSU) から直接フォークしたプロジェクトで、[KernelSU](https://github.com/tiann/KernelSU) 由来の Android 向け root 機能を継承しています。
- ARM64 で KPM をサポートするために [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) 0.13.5-2 のソースコードを取り込み、上流の [GPL-2.0](../manager/kpm/upstream/LICENSE) ライセンスを維持しています（[ソースの出典](../manager/kpm/SOURCE.txt)）。
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/)：KernelSU のアイデア元。
- [Magisk](https://github.com/topjohnwu/Magisk)：強力な root ツール。
- [genuine](https://github.com/brevent/genuine/)：apk v2 の署名検証。
- [Diamorphine](https://github.com/m0nad/Diamorphine): rootkit のスキル。
