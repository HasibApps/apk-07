<div align="center">

# ⏳ App Time Limiter

**App time সীমা নির্ধারণ করুন, ব্যবহার ট্র্যাক করুন, আর মনোযোগ ধরে রাখুন।**

[⬇️ APK ডাউনলোড](https://github.com/HasibApps/apk-07/releases/download/app-time-limiter-v3.0.0/app-time-limiter-v3.0.0.apk) · [📋 APK লিংক কপি](https://hasibapps.github.io/apk-07/)

</div>

> **ডাউনলোড:** [সরাসরি APK ডাউনলোড করুন](https://github.com/HasibApps/apk-07/releases/download/app-time-limiter-v3.0.0/app-time-limiter-v3.0.0.apk) · [লিংক কপি পেজ খুলুন](https://hasibapps.github.io/apk-07/)। GitHub README নিরাপত্তার কারণে সরাসরি JavaScript চালাতে দেয় না, তাই কপি বাটনটি GitHub Pages-এর ছোট কপি পেজে নিয়ে যায়। সেখানে **“ডাউনলোড লিংক কপি করুন”** চাপলে লিংক clipboard-এ কপি হবে।

## 📱 অ্যাপ পরিচিতি

App Time Limiter Android-এর জন্য একটি দৈনিক অ্যাপ-ব্যবহার নিয়ন্ত্রণ টুল। প্রতিটি নির্বাচিত অ্যাপের জন্য আলাদা সময়সীমা সেট করুন, আজকের ব্যবহার দেখুন এবং সীমা শেষ হলে অ্যাপটি খোলা আটকান।

| তথ্য | মান |
|---|---|
| সংস্করণ | **3.0** (`versionCode 3`) |
| Android package | `com.onegoogle.applimiter` |
| ন্যূনতম Android | **Android 7.0 (API 24)** |
| অ্যাপের নাম (ডিভাইসে) | One Google |
| APK | `app-time-limiter-v3.0.0.apk` |

## ✨ প্রধান ফিচার

- **প্রতি অ্যাপে দৈনিক সময়সীমা:** ঘণ্টা ও মিনিটে আলাদা limit নির্ধারণ, পরিবর্তন বা মুছে ফেলুন।
- **ব্যবহারের হিসাব:** প্রতিটি অ্যাপ আজ কতক্ষণ ব্যবহার হয়েছে এবং limit-এর কতটুকু বাকি—এক নজরে দেখুন; প্রয়োজনে Refresh করুন।
- **সীমা পেরোলে বাধা:** Usage Access ও Accessibility Service চালু থাকলে নির্ধারিত সীমা পেরোনো অ্যাপ খুলতে গেলে Home screen-এ ফেরত পাঠায়।
- **অ্যাপ খোঁজা ও ফিল্টার:** নাম বা package দিয়ে search করুন; সব অ্যাপ, সীমা দেওয়া অ্যাপ, অথবা আজ ব্যবহার করা অ্যাপ আলাদা করে দেখুন।
- **Background activity ও browser:** সাম্প্রতিক background activity এবং browser-এ ধরা পড়া সাম্প্রতিক domain দেখুন। Android-এর সীমাবদ্ধতার কারণে সাধারণ Stop বোতামটি System App Info খোলে—সেখান থেকে Force stop করতে হয়।
- **ঐচ্ছিক Shizuku mode:** Shizuku চালু ও অনুমোদিত থাকলে ADB-স্তরের অতিরিক্ত background guard এবং app-control সুবিধা ব্যবহার করা যায়; root প্রয়োজন হয় না।
- **অ্যাপ ব্যবহারে Wi-Fi বন্ধ:** সমর্থিত Shizuku mode-এ নির্দিষ্ট অ্যাপের দৈনিক ব্যবহারের সময়সীমায় Wi-Fi auto-off সেট করা যায়।
- **সুরক্ষা ও সেটিংস:** System Settings এবং Default Home Launcher স্বয়ংক্রিয়ভাবে সুরক্ষিত থাকে। Battery restriction ছাড় দেওয়ার নির্দেশনাও আছে।
- **সহজ নিয়ন্ত্রণ:** Dark/Light theme বদলানো, সব limit একসঙ্গে reset করা এবং প্রয়োজনীয় permission status দেখা।

## 📥 ইনস্টল ও প্রথমবার চালু

1. উপরের **APK ডাউনলোড** লিংক খুলে APK নামিয়ে নিন।
2. Android চাইলে browser বা file manager-কে **Install unknown apps** অনুমতি দিন, তারপর APK ইনস্টল করুন।
3. অ্যাপ খুলে **Usage Access** অনুমতি দিন—আজকের app usage পড়ার জন্য এটি দরকার।
4. সীমা কার্যকর হলে **Accessibility Service** চালু করুন। এটি limit পেরোনো app শনাক্ত করে Home-এ ফেরায়।
5. নির্মাতার battery management অ্যাপটিকে বন্ধ করলে নির্ভরযোগ্যতা কমতে পারে; তাই Settings থেকে battery restriction শিথিল করার কথা বিবেচনা করুন।
6. Shizuku-ভিত্তিক ঐচ্ছিক সুবিধার জন্য আগে Shizuku চালু ও অনুমোদন দিন, তারপর অ্যাপের Settings-এ mode চালু করুন।

> **গোপনীয়তা ও Android সীমা:** অ্যাপটি Android Usage Access/Accessibility permission ব্যবহার করে। সাধারণ Android API দিয়ে অন্য অ্যাপকে নীরবে force-stop করা যায় না; Background Apps অংশ থেকে System App Info-তে গিয়ে ম্যানুয়ালি Force stop করুন। Shizuku সুবিধার জন্য Shizuku আলাদাভাবে চালু ও অনুমোদিত থাকতে হবে।

## 🛠️ GitHub Actions build ও signing

`.github/workflows/build.yml` GitHub Actions-এ **signed release APK** তৈরি করে, build artifact সংরক্ষণ করে এবং `app-time-limiter-v3.0.0` নামে GitHub Release-এ APK ও SHA-256 checksum প্রকাশ করে। যদি signing secrets না থাকে এবং এই version-এর Release এখনো না থাকে, workflow runner-এ নতুন অস্থায়ী signing certificate তৈরি করে প্রথম APK প্রকাশ করতে পারে। সেই private key build শেষে রাখা হয় না—ফলে ভিন্ন certificate-এ তৈরি পরবর্তী APK দিয়ে এই ইনস্টলেশন update হবে না; update করতে app uninstall করে নতুন APK install করতে হবে। স্থায়ী certificate দিয়ে পরবর্তী update প্রকাশের জন্য নিচের secrets সেট করুন। কোনো keystore বা password repository-তে commit করবেন না।

স্থায়ী upload key ব্যবহার করতে GitHub repository → **Settings → Secrets and variables → Actions → New repository secret**-এ এই তিনটি secret যোগ করুন:

- `ANDROID_KEYSTORE_BASE64` — `upload` alias-সহ keystore ফাইলের এক লাইনের Base64
- `ANDROID_KEYSTORE_PASSWORD` — keystore password
- `ANDROID_KEY_PASSWORD` — `upload` key password

Linux/macOS-এ key বানানোর উদাহরণ (ফাইলটি নিরাপদ স্থানে রাখুন; হারালে পরবর্তী আপডেট একই signing key দিয়ে করা যাবে না):

```bash
keytool -genkeypair -v -keystore app-time-limiter-release.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
base64 -w 0 app-time-limiter-release.jks
```

এখানে তৈরি করা Base64 output-টি `ANDROID_KEYSTORE_BASE64` secret-এ দিন। Build workflow-টি যে branch-এ সেট করা আছে সেখানে push করলে বা Actions থেকে **Build and publish signed APK** চালালে build ও Release প্রকাশ হবে। GitHub Pages-এর copy page চালু করতে repository **Settings → Pages → Build and deployment → Source: GitHub Actions** নির্বাচন করুন; তারপর **Publish APK copy page** workflow চালান।

## 🔗 লিংক

- [সর্বশেষ GitHub Release](https://github.com/HasibApps/apk-07/releases/tag/app-time-limiter-v3.0.0)
- [সরাসরি APK](https://github.com/HasibApps/apk-07/releases/download/app-time-limiter-v3.0.0/app-time-limiter-v3.0.0.apk)
- [APK লিংক কপি পেজ](https://hasibapps.github.io/apk-07/)
- [Repository](https://github.com/HasibApps/apk-07)
