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
  <strong>Polski</strong> ·
  <a href="README_PT-BR.md">Português (Brasil)</a> ·
  <a href="README_TR.md">Türkçe</a> ·
  <a href="README_RU.md">Русский</a> ·
  <a href="README_VI.md">Tiếng Việt</a> ·
  <a href="README_ID.md">Indonesia</a> ·
  <a href="README_IW.md">עברית</a> ·
  <a href="README_IN.md">हिंदी</a> ·
  <a href="README_IT.md">Italiano</a>
</p>

<p align="center">Rozwiązanie root oparte na jądrze dla urządzeń z systemem Android.</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">Grupa dyskusyjna</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">Zgłoś problem</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## Funkcje MortisSU

- Wbudowane KPM i menedżer wtyczek są dostępne na ARM64. Na ekranie instalacji możesz zachować ustawienia jądra, zastosować poprawkę lub ją cofnąć, także podczas obsługiwanych instalacji OTA. Instalacje przez AnyKernel pomijają poprawkę KPM.
- Ekran główny wyświetla wersje poprawki jądra, metamodułu i implementacji Zygisk.

## Cechy

1. Oparte na jądrze `su` i zarządzanie dostępem roota.
2. System modułów oparty na [metamodules](https://kernelsu.org/guide/metamodule.html): Wtykowa infrastruktura dla modyfikacji systemless.

## Kompatybilność

KernelSU oficjalnie obsługuje urządzenia z Androidem GKI 2.0 (z jądrem 5.10+), starsze jądra (4.14+) są również kompatybilne, ale musisz sam skompilować jądro.

WSA i Android oparty na kontenerach również powinny działać ze zintegrowanym KernelSU.

Obecnie obsługiwane są architektury `arm64-v8a` oraz `x86_64`.

> [!CAUTION]
> Nowsze wersje jądra wprowadzają zmianę, która powoduje awarię KernelSU i może wywołać kernel panic na `x86_64`! Sprawdź stronę internetową po więcej informacji!

## Użycie

- [Instalacja](https://kernelsu.org/guide/installation.html)
- [Jak skompilować?](https://kernelsu.org/guide/how-to-build.html)

## Tłumaczenie

Aby pomóc w tłumaczeniu KernelSU lub ulepszyć istniejące tłumaczenia, użyj [Weblate](https://hosted.weblate.org/engage/kernelsu/). PR tłumaczenia Managera nie jest już akceptowany, ponieważ będzie kolidował z Weblate.

## Dyskusja

- [Kanał ONextBox (@ONextBox)](https://t.me/ONextBox)
- [Grupa dyskusyjna (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [Zgłoś problem](https://github.com/MiToverG422/MortisSU/issues)
- Telegram: [@KernelSU](https://t.me/KernelSU)
- [Kanał KowSU (@kowsu_build)](https://t.me/kowsu_build)

## Bezpieczeństwo

Informacje na temat zgłaszania luk w zabezpieczeniach w KernelSU można znaleźć w pliku [SECURITY.md](/SECURITY.md).

## Licencja

- Pliki w katalogu `kernel` i `uapi` są na licencji [GPL-2-only](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html).
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## Podziękowania

- MortisSU jest bezpośrednim forkiem [KowSU](https://github.com/KOWX712/KernelSU) i wywodzi swój mechanizm dostępu root w Androidzie z [KernelSU](https://github.com/tiann/KernelSU).
- MortisSU zawiera kod źródłowy [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) 0.13.5-2, zapewniający obsługę KPM na ARM64, i zachowuje licencję [GPL-2.0](../manager/kpm/upstream/LICENSE) projektu źródłowego. [Szczegóły kodu źródłowego](../manager/kpm/SOURCE.txt).
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/): pomysłodawca KernelSU.
- [Magisk](https://github.com/topjohnwu/Magisk): implementacja sepolicy.
- [genuine](https://github.com/brevent/genuine/): walidacja podpisu apk v2.
- [Diamorphine](https://github.com/m0nad/Diamorphine): cenna znajomość rootkitów.
