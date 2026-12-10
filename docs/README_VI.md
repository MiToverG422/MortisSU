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
  <strong>Tiếng Việt</strong> ·
  <a href="README_ID.md">Indonesia</a> ·
  <a href="README_IW.md">עברית</a> ·
  <a href="README_IN.md">हिंदी</a> ·
  <a href="README_IT.md">Italiano</a>
</p>

<p align="center">Giải pháp root thông qua thay đổi trên Kernel hệ điều hành cho các thiết bị Android.</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">Nhóm thảo luận</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">Báo cáo sự cố</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## Tính năng riêng của MortisSU

- Tích hợp sẵn KPM và trình quản lý plugin trên ARM64. Trên màn hình cài đặt, bạn có thể chọn theo cấu hình của nhân, vá hoặc gỡ bản vá. Các tùy chọn này cũng có trong những lần cài đặt OTA được hỗ trợ. Quy trình cài đặt bằng AnyKernel bỏ qua bước vá KPM.
- Màn hình chính hiển thị phiên bản bản vá nhân, phiên bản mô-đun meta và phiên bản của triển khai Zygisk đang dùng.

## Tính năng

1. Hỗ trợ gói thực thi `su` và quản lý quyền root.
2. Hệ thống mô-đun thông qua [metamodules](https://kernelsu.org/vi_VN/guide/metamodule.html): Cơ sở hạ tầng có thể cắm cho các sửa đổi systemless.
3. [App Profile](https://kernelsu.org/guide/app-profile.html): Hạn chế quyền root của ứng dụng.

## Tình trạng tương thích

KernelSU chính thức hỗ trợ các thiết bị Android với kernel GKI 2.0 (phiên bản kernel 5.10+), các phiên bản kernel cũ hơn (4.14+) cũng tương thích, nhưng bạn cần phải tự biên dịch.

WSA, ChromeOS và Android dựa trên container(container-based) cũng được hỗ trợ bởi KernelSU.

Hiện tại, các kiến trúc `arm64-v8a` và `x86_64` được hỗ trợ.

> [!CAUTION]
> Các phiên bản kernel gần đây đã áp dụng một thay đổi lớn có thể khiến KernelSU gặp lỗi và có khả năng gây ra kernel panic trên `x86_64`! Hãy kiểm tra trang web để biết thêm thông tin!

## Sử dụng

- [Hướng dẫn cài đặt](https://kernelsu.org/vi_VN/guide/installation.html)
- [Cách để build?](https://kernelsu.org/vi_VN/guide/how-to-build.html)
- [Trang web KernelSU](https://kernelsu.org/vi_VN/)

## Hỗ trợ dịch

Nếu bạn muốn hỗ trợ dịch KernelSU sang một ngôn ngữ khác hoặc cải thiện các bản dịch trước, vui lòng sử dụng [Weblate](https://hosted.weblate.org/engage/kernelsu/).

## Thảo luận

- [Kênh ONextBox (@ONextBox)](https://t.me/ONextBox)
- [Nhóm thảo luận (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [Báo cáo sự cố](https://github.com/MiToverG422/MortisSU/issues)
- Telegram: [@KernelSU](https://t.me/KernelSU)
- [Kênh KowSU (@kowsu_build)](https://t.me/kowsu_build)

## Giấy phép

- Tất cả các file trong thư mục `kernel` và `uapi` dùng giấy phép [GPL-2-only](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html).
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## Lời cảm ơn

- MortisSU là bản fork trực tiếp từ [KowSU](https://github.com/KOWX712/KernelSU) và kế thừa hệ thống root cho Android từ [KernelSU](https://github.com/tiann/KernelSU).
- Mã nguồn [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) 0.13.5-2 được tích hợp để hỗ trợ KPM trên ARM64 và giữ nguyên giấy phép [GPL-2.0](../manager/kpm/upstream/LICENSE) của dự án gốc ([Chi tiết nguồn](../manager/kpm/SOURCE.txt)).
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/): ý tưởng cho KernelSU.
- [Magisk](https://github.com/topjohnwu/Magisk): công cụ root mạnh mẽ.
- [genuine](https://github.com/brevent/genuine/): phương pháp xác thực apk v2.
- [Diamorphine](https://github.com/m0nad/Diamorphine): các phương pháp ẩn của rootkit.
