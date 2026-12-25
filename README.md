# Zhakkir — ذَكِّر

A lightweight, open-source Android application for morning and evening Adhkar (remembrances) and periodic Salawat reminders, featuring customizable audio alerts and an eye-friendly dark charcoal reading mode.

[Website](https://abdulrhmanpromax.github.io/#zhakkir) · [Latest Release (APK)](https://github.com/abdulrhmanpromax/zhakkir/releases/latest) · [Report an Issue](https://github.com/abdulrhmanpromax/zhakkir/issues) · [العربية](#العربية)

---

## Features

- **Morning & Evening Adhkar:** Clean Arabic reading experience designed for focus and comfort.
- **Periodic Reminders:** Lightweight audio and text reminders for Adhkar and Salawat with customizable notification sounds.
- **Charcoal Dark Mode:** Low-contrast dark theme crafted to reduce eye strain.
- **Bilingual Support:** Arabic and English (`ar`, `en`) resource configurations.
- **Automated Builds:** Android APK workflow powered by GitHub Actions (`.github/workflows/build-apk.yml`).

## Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Application ID:** `com.aistudio.dhikr.krmvqz`
- **Minimum SDK:** Android 7.0 (`minSdk = 24`)
- **Target / Compile SDK:** `targetSdk = 36`
- **Version:** `3.0` (`versionCode = 3`)

## Download

Get the latest prebuilt APK from the [GitHub Releases](https://github.com/abdulrhmanpromax/zhakkir/releases/latest) page.

## Build from Source

### Prerequisites
- Android Studio (latest stable) or JDK 17+
- Android SDK (`compileSdk 36`)

### Steps
```bash
git clone https://github.com/abdulrhmanpromax/zhakkir.git
cd zhakkir
./gradlew assembleDebug
```

> To build a signed release (`./gradlew assembleRelease`), configure `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` as environment variables.

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a Pull Request.

## License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for details.

---

<div dir="rtl" id="العربية">

## العربية

تطبيق أندرويد خفيف ومفتوح المصدر لأذكار الصباح والمساء والتذكير الدوري بالصلاة على النبي ﷺ، مع تنبيهات صوتية ونصية ووضع قراءة ليلي فحمي مريح للعين.

- **المميزات:** أذكار الصباح والمساء، تذكير دوري مع أصوات مخصصة، وضع ليلي فحمي، ودعم اللغتين العربية والإنجليزية.
- **التقنيات:** Kotlin + Jetpack Compose (`minSdk = 24`، `targetSdk = 36`).
- **التحميل:** من [صفحة الإصدارات](https://github.com/abdulrhmanpromax/zhakkir/releases/latest).
- **البناء من المصدر:** نفّذ `./gradlew assembleDebug` بعد استنساخ المستودع.
- **المساهمة:** راجع [CONTRIBUTING.md](CONTRIBUTING.md) لخطوات المساهمة وفتح Pull Requests.
- **الترخيص:** مرخّص بموجب [رخصة MIT](LICENSE).

</div>
