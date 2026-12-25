<div align="center">

<img src="https://abdulrhmanpromax.github.io/icons/zhakkir.png" width="88" alt="Zhakkir Icon" />

# Zhakkir — ذَكِّر

**Offline-first, ad-free Islamic companion Android app built with Kotlin & Jetpack Compose**

[![Build Android APK](https://img.shields.io/github/actions/workflow/status/abdulrhmanpromax/zhakkir/build-apk.yml?style=for-the-badge&label=BUILD_APK&color=0C1B3D&logo=githubactions&logoColor=D4A017)](https://github.com/abdulrhmanpromax/zhakkir/actions/workflows/build-apk.yml)
[![License: MIT](https://img.shields.io/badge/LICENSE-MIT-D4A017?style=for-the-badge&logo=opensourceinitiative&logoColor=0C1B3D)](LICENSE)
![Kotlin](https://img.shields.io/badge/KOTLIN-JETPACK_COMPOSE-0C1B3D?style=for-the-badge&logo=kotlin&logoColor=D4A017)
![Android](https://img.shields.io/badge/ANDROID-API_24%E2%80%9336-111318?style=for-the-badge&logo=android&logoColor=D4A017)

[App Page](https://abdulrhmanpromax.github.io/#zhakkir) · [Download APK](https://github.com/abdulrhmanpromax/zhakkir/releases/latest) · [Report a Bug](https://github.com/abdulrhmanpromax/zhakkir/issues/new/choose) · [Changelog](CHANGELOG.md) · [العربية](#العربية)

<br/>

<img src="https://abdulrhmanpromax.github.io/images/zhakkir.jpg" alt="Zhakkir App Showcase" width="100%" />

</div>

---

## Key Features

- **Today Dashboard (`اليوم`):** Daily progress overview, contextual reminders, and quick actions.
- **Adhkar & Ruqyah (`الأذكار`):** Morning, evening, and contextual remembrances with periodic Salawat & bundled audio alerts.
- **Quran (`القرآن`):** Clean offline Surah catalog and distraction-free reading experience.
- **Islamic Knowledge (`العلم`):** Structured offline content including Hadith, Mutoon, Noorania basics, and Khawater audio reflections.
- **Prayer & Tools (`الصلاة والأدوات`):**
  - Offline Prayer Times & Hijri Calendar engines
  - Qibla Compass & Zakat Calculator
- **Android System Integrations:**
  - 3 Home Screen Widgets (Next Prayer, Salawat Counter, Contextual Dhikr)
  - Quick Settings Tile & Quick Tasbih overlay activity
  - Exact alarm scheduling (`AlarmManager`) with boot & time-change rescheduling
  - Foreground audio service for bundled offline `.ogg` audio playback
  - Shareable card generator & local backup/restore manager
- **Reading Themes:** Charcoal Dark mode and Warm Paper mode designed for low eye strain.

## Tech Stack & Architecture

- **Language & UI:** Kotlin · Jetpack Compose · Material 3
- **Persistence:** Room Database · Preferences Repository · Local Backup Manager
- **Modules:** `data/` · `domain/` · `engine/` · `ui/` · `service/` · `worker/` · `widget/`
- **Application ID:** `com.aistudio.dhikr.krmvqz` · **SDK:** `minSdk 24` / `targetSdk 36` · **Version:** `3.0`

## Download & Build

- **Prebuilt APK:** [GitHub Releases (latest)](https://github.com/abdulrhmanpromax/zhakkir/releases/latest)

```bash
git clone https://github.com/abdulrhmanpromax/zhakkir.git
cd zhakkir
./gradlew assembleDebug
```

> For signed release builds (`./gradlew assembleRelease`), configure `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD`.

## Governance & License

[Contributing](CONTRIBUTING.md) · [Code of Conduct](CODE_OF_CONDUCT.md) · [Security Policy](SECURITY.md) · [Changelog](CHANGELOG.md) · [MIT License](LICENSE)

---

<div dir="rtl" id="العربية">

## العربية

تطبيق أندرويد إسلامي مفتوح المصدر يعمل **بدون إنترنت** وبدون أي إعلانات، مبني بـ **Kotlin** و**Jetpack Compose**، ويجمع بين الأذكار اليومية والتذكير الصوتي بالصلاة على النبي ﷺ وأدوات المسلم اليومية في واجهة هادئة ومريحة للعين.

- **الأقسام:** اليوم، الأذكار والرقية، القرآن الكريم، العلم (الأحاديث والمتون والنورانية والخواطر الصوتية)، والصلاة والأدوات (مواقيت الصلاة، الهجري، القبلة، الزكاة).
- **تكامل أندرويد:** 3 ويدجات للشاشة الرئيسية، أيقونة تسبيح سريع في شريط الإعدادات، منبهات دقيقة، وصوتيات مدمجة.
- **التحميل:** من [صفحة الإصدارات](https://github.com/abdulrhmanpromax/zhakkir/releases/latest) أو البناء عبر `./gradlew assembleDebug`.

</div>

---

<div align="center">

<a href="https://github.com/abdulrhmanpromax">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/abdulrhmanpromax/abdulrhmanpromax/main/assets/emblem-dark.png" />
    <source media="(prefers-color-scheme: light)" srcset="https://abdulrhmanpromax.github.io/brand/emblem.png" />
    <img src="https://raw.githubusercontent.com/abdulrhmanpromax/abdulrhmanpromax/main/assets/emblem-dark.png" height="30" align="absmiddle" alt="Emblem" />
  </picture>
  &nbsp;&nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/abdulrhmanpromax/abdulrhmanpromax/main/assets/wordmark-dark.png" />
    <source media="(prefers-color-scheme: light)" srcset="https://abdulrhmanpromax.github.io/brand/wordmark.png" />
    <img src="https://raw.githubusercontent.com/abdulrhmanpromax/abdulrhmanpromax/main/assets/wordmark-dark.png" height="28" align="absmiddle" alt="ABDULRAHMAN AL-DHARHANI" />
  </picture>
</a>

<sub>Part of the <a href="https://abdulrhmanpromax.github.io">Abdulrahman Al-Dharhani</a> Open-Source Suite</sub>

</div>
