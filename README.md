# One Google — App Time Limiter

Android অ্যাপ ব্যবহারের সময় নিয়ন্ত্রণ এবং সাম্প্রতিক ব্যাকগ্রাউন্ড অ্যাপ/ব্রাউজার কার্যকলাপ দেখার জন্য একটি ব্যক্তিগত productivity app।

<p align="center">
  <a href="https://github.com/HasibApps/apk-07/releases/latest"><strong>সর্বশেষ APK ডাউনলোড করুন</strong></a>
  · <a href="https://github.com/HasibApps/apk-07/releases">সব Release</a>
  · <a href="https://github.com/HasibApps/apk-07/actions/workflows/android-release.yml">Build workflow</a>
</p>

## APK-এর তথ্য

| বিষয় | তথ্য |
|---|---|
| অ্যাপের নাম | One Google |
| Android package / application ID | `com.onegoogle.applimiter` |
| বর্তমান প্রকল্প সংস্করণ | `1.0` (version code `1`) |
| সর্বনিম্ন Android সংস্করণ | Android 7.0 (API 24) |
| Build target | Android API 36, extension 1 |
| Release ফাইল | `One-Google.apk` |
| APK ডাউনলোড | [সর্বশেষ Release থেকে APK](https://github.com/HasibApps/apk-07/releases/latest/download/One-Google.apk) |
| SHA-256 | প্রতিটি Release-এর `One-Google.apk.sha256` ফাইলে |

> নতুন Release প্রকাশিত হলে উপরের “সর্বশেষ APK” লিংকটি স্বয়ংক্রিয়ভাবে সর্বশেষ সংস্করণ দেখাবে।

## কী কী করা যায়

- ইনস্টল করা অ্যাপের আজকের ব্যবহার সময় দেখা এবং অ্যাপভিত্তিক দৈনিক সময়সীমা নির্ধারণ।
- নির্ধারিত সীমা শেষ হলে Accessibility Service-এর সাহায্যে সীমাবদ্ধ অ্যাপ থেকে Home screen-এ ফেরা।
- অ্যাপ খোঁজা ও তালিকা ফিল্টার করা—সব অ্যাপ, সীমাবদ্ধ অ্যাপ, অথবা আজ ব্যবহার করা অ্যাপ।
- সম্প্রতি সক্রিয় ব্যাকগ্রাউন্ড অ্যাপ এবং ইনস্টল করা ব্রাউজার দেখা; সমর্থিত ক্ষেত্রে সাম্প্রতিক ভিজিট করা ডোমেইনও দেখানো হয়।
- Android-এর সীমাবদ্ধতার কারণে অন্য অ্যাপকে নীরবে force-stop করা হয় না। “Stop / App Info” Android-এর App Info খুলে দেয়, যেখানে ব্যবহারকারী নিজে Force stop করতে পারেন।
- Light/Dark theme, সব সীমা reset, এবং background protection সম্পর্কিত সেটিংস।

## প্রয়োজনীয় অনুমতি

প্রধান কার্যকারিতার জন্য অ্যাপের Setup অংশ থেকে নিচের অনুমতিগুলো চালু করতে হতে পারে:

1. **Usage Access** — দৈনিক অ্যাপ ব্যবহারের সময় পড়ার জন্য।
2. **Accessibility Service** — নির্ধারিত সময়সীমা পেরোলে সীমাবদ্ধ অ্যাপ থেকে Home-এ ফেরানোর জন্য।
3. **Battery optimization থেকে ছাড়** — কিছু নির্মাতার ফোনে background guard সচল রাখতে সহায়তা করে।

অ্যাপটি নিজে থেকেই অনুমতি চালু করে না; Android Settings-এ ব্যবহারকারীকে অনুমতি দিতে হবে। Accessibility অনুমতি চালু করার আগে সার্ভিসের বর্ণনা পড়ে নিন।

## GitHub Actions দিয়ে signed APK তৈরি ও Release

`.github/workflows/android-release.yml` প্রয়োজনীয় signing secrets সেট করা থাকলে প্রতিটি branch push-এ signed release APK build ও test করে এবং Actions artifact হিসেবে ৩০ দিনের জন্য রাখে। `v*` format-এর tag push করলে সফল build-এর APK ও SHA-256 ফাইল GitHub Release-এ প্রকাশ করে। Secrets না থাকলে workflow ইচ্ছাকৃতভাবে error দিয়ে থামে; সেটআপের ধাপ নিচে আছে।

### Signing key একবার সেটআপ

একই Android signing certificate রাখতে হলে একটি release key **একবারই** তৈরি করে নিরাপদে ব্যাকআপ রাখতে হবে। Key হারালে বা বদলালে আগের key দিয়ে sign করা ইনস্টলেশনের ওপর নতুন APK আপডেট করা যাবে না। Private key কখনো source code-এ commit করবেন না।

Java `keytool` ব্যবহার করে PKCS#12 key তৈরি করুন (alias অবশ্যই `upload`):

```sh
keytool -genkeypair -v \
  -storetype PKCS12 \
  -keystore release-key.p12 \
  -alias upload \
  -keyalg RSA -keysize 3072 -validity 10000
```

Store password ও key password-সহ নিচের মানগুলো GitHub Actions workflow secrets হিসেবে সেট করুন:

- `ANDROID_KEYSTORE_BASE64` — `release-key.p12` ফাইলের এক লাইনের Base64 মান। Linux/macOS-এ: `base64 < release-key.p12 | tr -d '\n' | gh secret set ANDROID_KEYSTORE_BASE64 --repo HasibApps/apk-07`
- `ANDROID_KEYSTORE_PASSWORD` — key তৈরি করার সময় নির্ধারিত keystore password।
- `ANDROID_KEY_PASSWORD` — key password (PKCS#12-এর জন্য একই password ব্যবহার করা সহজ)।

Password দুটো নিরাপদভাবে secret-এ দিন, shell history-তে plaintext লিখবেন না। উদাহরণস্বরূপ interactive terminal-এ password নিয়ে `printf '%s' "$STORE_PASSWORD" | gh secret set ANDROID_KEYSTORE_PASSWORD --repo HasibApps/apk-07` চালান; key password-এর জন্য একইভাবে `ANDROID_KEY_PASSWORD` সেট করুন। GitHub repository-র **Settings → Secrets and variables → Actions** থেকেও এই তিনটি repository secret যোগ করা যায়।

এই key পুনরায় তৈরি করবেন না। পরবর্তী সব build একই key ও একই alias দিয়ে sign হবে। Key ও password-এর নিরাপদ offline backup রাখুন।

### Release প্রকাশ

1. উপরের তিনটি repository secret সেট করুন।
2. পরিবর্তন push হলে branch build Actions-এ চলবে; ফলাফল workflow run-এর **Artifacts** থেকে পাওয়া যাবে।
3. Release তৈরি করতে version tag push করুন, যেমন `git tag v1.0.0 && git push origin v1.0.0`। Tag build সফল হলে `One-Google.apk` এবং `One-Google.apk.sha256` Release-এ যুক্ত হবে।

## Build configuration

- Android Gradle Plugin: `9.1.1`
- Gradle: `9.3.1`
- Java: `17`
- Module: `app`

Workflow signed APK-র signature যাচাই করে তারপর artifact বা Release-এ প্রকাশ করে। স্থানীয় development-এর জন্য Android Studio-তে repository খুলুন; `.env.example`-এ ঐচ্ছিক environment configuration-এর নমুনা আছে। `.env`, signing key বা passwords commit করবেন না।

## উৎস কোড

প্রকল্পটি repository-তে দেওয়া `app-time-limiter (2).zip` থেকে নেওয়া Android Studio/Kotlin অ্যাপ। বিস্তারিত build configuration `app/build.gradle.kts` এবং dependency version `gradle/libs.versions.toml`-এ আছে।
