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
  <strong>עברית</strong> ·
  <a href="README_IN.md">हिंदी</a> ·
  <a href="README_IT.md">Italiano</a>
</p>

<p align="center">פתרון לניהול root מבוסס על Kernel עבור מכשירי Android.</p>

<p align="center">
  <a href="https://t.me/ONextBox">@ONextBox</a> ·
  <a href="https://t.me/ONextBox_Chat">קבוצת דיון</a> ·
  <a href="https://github.com/MiToverG422/MortisSU/issues">דיווח על בעיה</a>
</p>

<p align="center">
  <a href="https://github.com/MiToverG422/MortisSU/releases"><img src="https://img.shields.io/github/v/release/MiToverG422/MortisSU?label=Release&amp;logo=github" alt="Latest MortisSU release"></a>
  <a href="https://hosted.weblate.org/engage/kernelsu/"><img src="https://img.shields.io/badge/Localization-Weblate-teal?logo=weblate" alt="Upstream KernelSU localization on Weblate"></a>
  <a href="https://t.me/ONextBox"><img src="https://img.shields.io/badge/Follow-Telegram-blue.svg?logo=telegram" alt="Follow ONextBox on Telegram"></a>
  <a href="../kernel/LICENSE"><img src="https://img.shields.io/badge/License-GPL%20v2-orange.svg?logo=gnu" alt="Kernel license GPL v2"></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange.svg?logo=gnu" alt="MortisSU license GPL-3.0"></a>
</p>

## תכונות של MortisSU

- האפליקציה כוללת תמיכה ב־KPM וניהול תוספים ב־ARM64. במסך ההתקנה אפשר להשתמש בהגדרת הליבה, להחיל טלאי או להסיר אותו. האפשרויות זמינות גם בהתקנות OTA נתמכות. בהתקנות AnyKernel מדלגים על שלב הטלאת KPM.
- במסך הבית מוצגות הגרסאות של טלאי הליבה, מודול המטא ומימוש Zygisk.

## תכונות

1. ניהול root ו־`su` מבוססים על Kernel.
2. מערכת מודולים מבוססת [metamodules](https://kernelsu.org/guide/metamodule.html): תשתית מודולרית לשינויים systemless.
3. [פרופיל אפליקציה](https://kernelsu.org/guide/app-profile.html): נעילת גישת root בכלוב.

## מצב תאימות

KernelSU תומך במכשירי Android GKI 2.0 (kernel 5.10+) באופן רשמי. לליבות ישנות (4.14+) יש גם תאימות, אך יידרש לבנות את הליבה באופן ידני.

באמצעות זה, תמיכה זמינה גם ל-WSA, ChromeOS ומכשירי Android המבוססים על מיכלים.

כיום, נתמכות הארכיטקטורות `arm64-v8a` ו-`x86_64`.

> [!CAUTION]
> גרסאות קרנל אחרונות יישמו שינוי שובר תאימות הגורם ל-KernelSU להיכשל ועלול לעורר kernel panic ב-`x86_64`! בדוק באתר למידע נוסף!

## שימוש

- [הוראות התקנה](https://kernelsu.org/guide/installation.html)
- [איך לבנות?](https://kernelsu.org/guide/how-to-build.html)
- [האתר של KernelSU](https://kernelsu.org/)

## תרגום

כדי לעזור בתרגום של KernelSU או לשפר תרגומים קיימים, יש להשתמש ב-[Weblate](https://hosted.weblate.org/engage/kernelsu/).

## דיון

- [ערוץ ONextBox (@ONextBox)](https://t.me/ONextBox)
- [קבוצת דיון (@ONextBox_Chat)](https://t.me/ONextBox_Chat)
- [דיווח על בעיה](https://github.com/MiToverG422/MortisSU/issues)
- Telegram: [@KernelSU](https://t.me/KernelSU)
- [ערוץ KowSU (@kowsu_build)](https://t.me/kowsu_build)

## רשיון

- קבצים תחת הספרייה `kernel` ו-`uapi` מוגנים על פי [GPL-2.0-only](https://www.gnu.org/licenses/old-licenses/gpl-2.0.en.html).
- MortisSU · [GPL-3.0-or-later](../LICENSE)
- KPatch-Next (`manager/kpm/upstream/`) · [GPL-2.0](../manager/kpm/upstream/LICENSE)

## קרדיטים

- MortisSU הוא פיצול ישיר של [KowSU](https://github.com/KOWX712/KernelSU) ויורש מ־[KernelSU](https://github.com/tiann/KernelSU) את התשתית לגישת root ב־Android.
- קוד המקור של [KPatch-Next](https://github.com/KernelSU-Next/KPatch-Next) בגרסה 0.13.5-2 משולב בפרויקט כדי לספק תמיכה ב־KPM ב־ARM64 ([פרטי קוד המקור](../manager/kpm/SOURCE.txt), [GPL-2.0](../manager/kpm/upstream/LICENSE)).
- [kernel-assisted-superuser](https://git.zx2c4.com/kernel-assisted-superuser/about/): הרעיון של KernelSU.
- [Magisk](https://github.com/topjohnwu/Magisk): הכלי הסופר חזק לניהול root.
- [genuine](https://github.com/brevent/genuine/): אימות חתימת apk v2.
- [Diamorphine](https://github.com/m0nad/Diamorphine): כמה יכולות רוט.
