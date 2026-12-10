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
  <strong>Türkçe</strong> ·
  <a href="README_RU.md">Русский</a> ·
  <a href="README_VI.md">Tiếng Việt</a> ·
  <a href="README_ID.md">Indonesia</a> ·
  <a href="README_IW.md">עברית</a> ·
  <a href="README_IN.md">हिंदी</a> ·
  <a href="README_IT.md">Italiano</a>
</p>

<p align="center">Android cihazlar için çekirdek tabanlı root çözümü.</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">Tartışma grubu</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">Sorun bildir</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## MortisSU özellikleri

- KPM desteği ve eklenti yönetimi ARM64'te uygulamaya dahildir. Kurulum ekranında çekirdek ayarını izleyebilir, yama uygulayabilir veya yamayı kaldırabilirsiniz. Bu seçenekler desteklenen OTA kurulumlarında da kullanılabilir. AnyKernel kurulumlarında KPM yama adımı atlanır.
- Ana ekran çekirdek yamasının, meta modülün ve Zygisk sağlayıcısının sürümlerini gösterir.

## Özellikler

1. Çekirdek-tabanlı `su` ve root erişimi yönetimi.
2. [metamodules](https://kernelsu.org/guide/metamodule.html)'ye dayalı modül sistemi: Sistemsiz modifikasyonlar için takılabilir altyapı.
3. [Uygulama profili](https://kernelsu.org/guide/app-profile.html): Root gücünü bir kafese kapatın.

## Uyumluluk Durumu

KernelSU resmi olarak Android GKI 2.0 cihazlarını (5.10+ çekirdekli) destekler, eski çekirdeklerle de (4.14+) uyumludur, ancak çekirdeği kendiniz derlemeniz gerekir.

Bununla birlikte; WSA, ChromeOS ve konteyner tabanlı Android'in tamamı desteklenmektedir.

Şu anda `arm64-v8a` ve `x86_64` mimarileri desteklenmektedir.

> [!CAUTION]
> Yeni çekirdek sürümleri, KernelSU'nun çökmesine ve `x86_64` üzerinde kernel panic tetiklemesine neden olabilecek uyumsuz bir değişiklik uyguladı! Daha fazla bilgi için web sitesini kontrol edin!

## Kullanım

- [Yükleme yönergeleri](https://kernelsu.org/guide/installation.html)
- [Nasıl derlenir?](https://kernelsu.org/guide/how-to-build.html)
- [KernelSU web sitesi](https://kernelsu.org/)

## Çeviri

KernelSU'nun başka dillere çevrilmesine veya mevcut çevirilerin iyileştirilmesine yardımcı olmak için lütfen [Weblate](https://hosted.weblate.org/engage/kernelsu/) kullanın. Yönetici uygulamasının PR ile çevirisi, Weblate ile çakışacağından artık kabul edilmeyecektir.

## Tartışma

- [ONextBox kanalı (@ONextBox)](https://t.me/ONextBox)
- [Tartışma grubu (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [Sorun bildir](https://github.com/MiToverG422/MortisSU/issues)
- Telegram: [@KernelSU](https://t.me/KernelSU)
- [KowSU kanalı (@kowsu_build)](https://t.me/kowsu_build)

## Güvenlik

KernelSU'daki güvenlik açıklarını bildirme hakkında bilgi için, bkz [SECURITY.md](/SECURITY.md).

## Lisans

- `kernel` ve `uapi` klasöründeki dosyalar [GPL-2-only](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html) lisansı altındadır.
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## Krediler

- MortisSU, doğrudan [KowSU](https://github.com/KOWX712/KernelSU) projesinden çatallanmıştır ve Android root altyapısını [KernelSU](https://github.com/tiann/KernelSU) projesinden devralır.
- ARM64 üzerinde KPM desteği sağlamak için [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) 0.13.5-2 kaynak kodu projeye entegre edilmiştir ([Kaynak kodu bilgileri](../manager/kpm/SOURCE.txt), [GPL-2.0](../manager/kpm/upstream/LICENSE)).
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/): KernelSU fikri.
- [Magisk](https://github.com/topjohnwu/Magisk): güçlü root aracı.
- [genuine](https://github.com/brevent/genuine/): apk v2 imza doğrulaması.
- [Diamorphine](https://github.com/m0nad/Diamorphine): bazı rootkit becerileri.
