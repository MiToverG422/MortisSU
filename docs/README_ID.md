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
  <a href="README_RU.md">Русский</a> ·
  <a href="README_VI.md">Tiếng Việt</a> ·
  <strong>Indonesia</strong> ·
  <a href="README_IW.md">עברית</a> ·
  <a href="README_IN.md">हिंदी</a> ·
  <a href="README_IT.md">Italiano</a>
</p>

<p align="center">Solusi root berbasis kernel untuk perangkat Android.</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">Grup diskusi</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">Laporkan masalah</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## Fitur khas MortisSU

- KPM dan pengelolaan plugin tersedia langsung di aplikasi pada ARM64. Pada halaman pemasangan, Anda dapat mengikuti pengaturan kernel, menerapkan patch, atau membatalkan patch. Pilihan ini juga tersedia untuk pemasangan OTA yang didukung. Pemasangan melalui AnyKernel melewati tahap patch KPM.
- Halaman utama menampilkan versi patch kernel, metamodul, dan implementasi Zygisk yang digunakan.

## Fitur

1. Akses `su` dan manajemen hak akses root berbasis kernel.
2. Sistem modul berbasis [metamodules](https://kernelsu.org/id_ID/guide/metamodule.html): Infrastruktur yang dapat dicopot-pasang untuk modifikasi systemless.
3. [Profil Aplikasi](https://kernelsu.org/guide/app-profile.html): Kendalikan hak akses root secara aman.

## Status Kompatibilitas

KernelSU secara resmi mendukung perangkat Android GKI 2.0 (dengan kernel 5.10+), kernel lama (4.14+) juga didukung, tetapi kernel perlu dikompilasi secara manual.

Dengan dukungan ini WSA, ChromeOS, dan Android berbasis kontainer semuanya dapat dijalankan.

Saat ini, arsitektur `arm64-v8a` dan `x86_64` sudah didukung.

> [!CAUTION]
> Versi kernel terbaru menerapkan perubahan besar yang menyebabkan KernelSU gagal dan berpotensi memicu kernel panic pada `x86_64`! Cek situs web untuk informasi lebih lanjut!

## Penggunaan

- [Pemasangan](https://kernelsu.org/id_ID/guide/installation.html)
- [Cara Build](https://kernelsu.org/id_ID/guide/how-to-build.html)
- [Situs KernelSU](https://kernelsu.org/id_ID/)

## Terjemahan

Untuk membantu penerjemahan KernelSU, kami tidak lagi menerima kontribusi terjemahan melalui Weblate. Semua terjemahan kini ditangani menggunakan LLM.

Jika Anda ingin menambahkan dukungan untuk bahasa baru, silakan buat PR (Pull Request). Harap diperhatikan bahwa perubahan pada terjemahan bahasa Inggris dan Mandarin yang sudah ada tidak akan diterima.

## Diskusi

- [Kanal ONextBox (@ONextBox)](https://t.me/ONextBox)
- [Grup diskusi (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [Laporkan masalah](https://github.com/MiToverG422/MortisSU/issues)
- Telegram: [@KernelSU](https://t.me/KernelSU)
- [Kanal KowSU (@kowsu_build)](https://t.me/kowsu_build)

## Keamanan

Untuk informasi mengenai pelaporan kerentanan keamanan di KernelSU, lihat [SECURITY.md](/SECURITY.md).

## Lisensi

- Berkas di bawah direktori `kernel` dan `uapi` berlisensi [GPL-2-only](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html).
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## Kredit

- MortisSU merupakan fork langsung dari [KowSU](https://github.com/KOWX712/KernelSU) dan mewarisi sistem root Android dari [KernelSU](https://github.com/tiann/KernelSU).
- Kode sumber [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) 0.13.5-2 diintegrasikan untuk mendukung KPM pada ARM64 dan tetap menggunakan lisensi [GPL-2.0](../manager/kpm/upstream/LICENSE) dari proyek asal ([Rincian sumber](../manager/kpm/SOURCE.txt)).
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/): Gagasan utama KernelSU.
- [Magisk](https://github.com/topjohnwu/Magisk): Alat root yang andal.
- [genuine](https://github.com/brevent/genuine/): Validasi tanda tangan APK v2.
- [Diamorphine](https://github.com/m0nad/Diamorphine): Beberapa keahlian rootkit.
