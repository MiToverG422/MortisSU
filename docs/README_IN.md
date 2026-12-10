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
  <a href="README_ID.md">Indonesia</a> ·
  <a href="README_IW.md">עברית</a> ·
  <strong>हिंदी</strong> ·
  <a href="README_IT.md">Italiano</a>
</p>

<p align="center">Android उपकरणों के लिए कर्नेल-आधारित रूट समाधान।</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">चर्चा समूह</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">समस्या की रिपोर्ट करें</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## MortisSU की ख़ासियतें

- ARM64 पर KPM और प्लगइन प्रबंधन ऐप में ही उपलब्ध हैं। इंस्टॉलेशन पेज पर कर्नेल की सेटिंग अपनाने, पैच लगाने या पैच हटाने का विकल्प है। ये विकल्प समर्थित OTA इंस्टॉलेशन में भी उपलब्ध हैं। AnyKernel से इंस्टॉल करते समय KPM पैचिंग का चरण छोड़ दिया जाता है।
- होम स्क्रीन पर कर्नेल पैच, मेटामॉड्यूल और Zygisk कार्यान्वयन के वर्शन दिखते हैं।

## विशेषताएँ

1. कर्नेल-आधारित `su` और रूट एक्सेस प्रबंधन।
2. [metamodules](https://kernelsu.org/guide/metamodule.html) पर आधारित मॉड्यूल प्रणाली: Systemless संशोधनों के लिए प्लगेबल इंफ्रास्ट्रक्चर।
3. [App Profile](https://kernelsu.org/guide/app-profile.html): Root शक्ति को पिंजरे में बंद कर दो।

## अनुकूलता अवस्था

KernelSU आधिकारिक तौर पर Android GKI 2.0 डिवाइस (कर्नेल 5.10+) का समर्थन करता है। पुराने कर्नेल (4.14+) भी संगत हैं, लेकिन कर्नेल को मैन्युअल रूप से बनाना होगा।

इसके साथ, WSA, ChromeOS और कंटेनर-आधारित Android सभी समर्थित हैं।

वर्तमान में, `arm64-v8a` और `x86_64` आर्किटेक्चर समर्थित हैं।

> [!CAUTION]
> हाल ही के कर्नेल संस्करणों में एक ऐसा बदलाव लागू किया गया है जिससे KernelSU विफल हो सकता है और `x86_64` पर कर्नेल पैनिक (kernel panic) ट्रिगर हो सकता है! अधिक जानकारी के लिए वेबसाइट देखें!

## प्रयोग

- [स्थापना निर्देश](https://kernelsu.org/guide/installation.html)
- [कैसे बनाना है ?](https://kernelsu.org/guide/how-to-build.html)
- [KernelSU वेबसाइट](https://kernelsu.org/)

## अनुवाद करना

KernelSU का अनुवाद करने या मौजूदा अनुवादों को बेहतर बनाने में सहायता के लिए, कृपया इसका उपयोग करें [Weblate](https://hosted.weblate.org/engage/kernelsu/).

## बहस

- [ONextBox चैनल (@ONextBox)](https://t.me/ONextBox)
- [चर्चा समूह (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [समस्या की रिपोर्ट करें](https://github.com/MiToverG422/MortisSU/issues)
- Telegram: [@KernelSU](https://t.me/KernelSU)
- [KowSU चैनल (@kowsu_build)](https://t.me/kowsu_build)

## लाइसेंस

- `Kernel` और `uapi` निर्देशिका के अंतर्गत फ़ाइलें हैं [GPL-2-only](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html)
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## आभार सूची

- MortisSU, [KowSU](https://github.com/KOWX712/KernelSU) का सीधा फ़ोर्क है और Android पर रूट एक्सेस के लिए [KernelSU](https://github.com/tiann/KernelSU) की आधारभूत प्रणाली का उपयोग करता है।
- ARM64 पर KPM समर्थन के लिए [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) 0.13.5-2 का सोर्स कोड प्रोजेक्ट में शामिल किया गया है ([सोर्स कोड का विवरण](../manager/kpm/SOURCE.txt), [GPL-2.0](../manager/kpm/upstream/LICENSE))।
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/): KernelSU विचार।
- [Magisk](https://github.com/topjohnwu/Magisk): शक्तिशाली root उपकरण।
- [genuine](https://github.com/brevent/genuine/): apk v2 हस्ताक्षर सत्यापन।
- [Diamorphine](https://github.com/m0nad/Diamorphine): कुछ रूटकिट कौशल।
