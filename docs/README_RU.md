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
  <a href="README_KR.md">한국어</a> ·
  <a href="README_PL.md">Polski</a> ·
  <a href="README_PT-BR.md">Português (Brasil)</a> ·
  <a href="README_TR.md">Türkçe</a> ·
  <strong>Русский</strong> ·
  <a href="README_VI.md">Tiếng Việt</a> ·
  <a href="README_ID.md">Indonesia</a> ·
  <a href="README_IW.md">עברית</a> ·
  <a href="README_IN.md">हिंदी</a> ·
  <a href="README_IT.md">Italiano</a>
</p>

<p align="center">Решение на основе ядра root для Android-устройств.</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">Группа обсуждений</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">Сообщить о проблеме</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## Особенности MortisSU

- Приложение включает поддержку KPM и управление плагинами на ARM64. На экране установки можно использовать настройки ядра, применить или снять патч. Эти варианты доступны и для поддерживаемых OTA-установок. При установке через AnyKernel шаг применения патча KPM пропускается.
- На главном экране отображаются версии патча ядра, метамодуля и реализации Zygisk.

## Особенности

1. Управление `su` и root-доступом на основе ядра.
2. Система модулей на основе [metamodules](https://kernelsu.org/ru_RU/guide/metamodule.html): Подключаемая инфраструктура для безсистемных модификаций.
3. [Профиль приложений](https://kernelsu.org/ru_RU/guide/app-profile.html): Запри корневую силу в клетке.

## Совместимость

KernelSU официально поддерживает устройства на базе Android GKI 2.0 (с ядром 5.10+), старые ядра (4.14+) также совместимы, но для этого необходимо собрать ядро самостоятельно.

WSA и Android на основе контейнеров также должны работать с интегрированным KernelSU.

В настоящее время поддерживаются архитектуры `arm64-v8a` и `x86_64`.

> [!CAUTION]
> В последних версиях ядра реализовано критическое изменение, из-за которого KernelSU перестает работать и может вызвать панику ядра (kernel panic) на `x86_64`! Дополнительную информацию смотрите на сайте!

## Использование

- [Установка](https://kernelsu.org/ru_RU/guide/installation.html)
- [Как собрать?](https://kernelsu.org/ru_RU/guide/how-to-build.html)
- [Сайт KernelSU](https://kernelsu.org/ru_RU/)

## Обсуждение

- [Канал ONextBox (@ONextBox)](https://t.me/ONextBox)
- [Группа обсуждений (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [Сообщить о проблеме](https://github.com/MiToverG422/MortisSU/issues)
- Telegram: [@KernelSU](https://t.me/KernelSU)
- [Канал KowSU (@kowsu_build)](https://t.me/kowsu_build)

## Лицензия

- Файлы в директории `kernel` и `uapi` [GPL-2-only](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html).
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## Благодарности

- MortisSU — прямой форк проекта [KowSU](https://github.com/KOWX712/KernelSU), унаследовавший от [KernelSU](https://github.com/tiann/KernelSU) компоненты для управления root-доступом в Android.
- Исходный код [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) 0.13.5-2 интегрирован в проект для поддержки KPM на ARM64 ([сведения об исходном коде](../manager/kpm/SOURCE.txt), [GPL-2.0](../manager/kpm/upstream/LICENSE)).
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/): идея KernelSU.
- [Magisk](https://github.com/topjohnwu/Magisk): реализация sepolicy.
- [genuine](https://github.com/brevent/genuine/): проверка подписи apk v2.
- [Diamorphine](https://github.com/m0nad/Diamorphine): некоторые навыки руткита.
