<div align="center">

# ⏱️ App Time Limiter

**ফোন ব্যবহারে নিয়ন্ত্রণ আনুন—প্রতিটি অ্যাপের জন্য নিজের দৈনিক সময়সীমা নির্ধারণ করুন।**

[⬇️ APK ডাউনলোড](https://github.com/HasibApps/apk-07/releases/latest/download/app-time-limiter-v2.0.apk) · [📋 ডাউনলোড লিংক কপি করুন](https://hasibapps.github.io/apk-07/)

**সংস্করণ:** 2.0 &nbsp; · &nbsp; **Android:** 7.0+ (API 24+) &nbsp; · &nbsp; **Package:** `com.onegoogle.applimiter`

</div>

---

## 📥 APK ডাউনলোড

- **[সর্বশেষ signed APK ডাউনলোড করুন](https://github.com/HasibApps/apk-07/releases/latest/download/app-time-limiter-v2.0.apk)**
- [GitHub Release-এর বিবরণ ও অন্যান্য ফাইল দেখুন](https://github.com/HasibApps/apk-07/releases/latest)
- **[ডাউনলোড লিংক কপি পেজ](https://hasibapps.github.io/apk-07/)**-এ গিয়ে বোতামে চাপলে সরাসরি APK লিংক ক্লিপবোর্ডে কপি হবে। GitHub README নিজে JavaScript চালায় না, তাই কপি বোতামটি `docs/index.html` hosted পেজে রাখা হয়েছে। এই সেশনের GitHub সংযোগে Pages সক্রিয় করার অনুমতি পাওয়া যায়নি (API 403); Pages চালু না হওয়া পর্যন্ত পেজের লিংকটি কাজ নাও করতে পারে। APK-এর সরাসরি Release download link উপরে দেওয়া আছে।

> APK ইনস্টল করতে Android-এর “Install unknown apps” অনুমতি দিতে হতে পারে। নিরাপত্তার জন্য কেবল এই রিপোজিটরির GitHub Release থেকেই APK নিন।

## ✨ প্রধান ফিচার

- **প্রতি অ্যাপের দৈনিক সময়সীমা:** ইনস্টল করা অ্যাপের জন্য ঘণ্টা ও মিনিটে আলাদা সীমা সেট, পরিবর্তন বা সরিয়ে ফেলুন।
- **সীমা পার হলে বাধা:** নির্ধারিত সময় শেষ হলে অ্যাপটি ব্যবহার চালিয়ে যাওয়া ঠেকাতে Home screen-এ ফেরত পাঠায়।
- **আজকের ব্যবহার ও অগ্রগতি:** দৈনিক foreground usage এবং নির্ধারিত সীমার তুলনায় অগ্রগতি দেখায়।
- **খোঁজ ও দ্রুত ফিল্টার:** অ্যাপের নাম/প্যাকেজ দিয়ে সার্চ; সব অ্যাপ, সীমা দেওয়া অ্যাপ, অথবা আজ ব্যবহার করা অ্যাপ আলাদা করে দেখুন।
- **ব্যাকগ্রাউন্ড অ্যাপ ও ওয়েবসাইটের তথ্য:** সাম্প্রতিক অ্যাপ কার্যকলাপ এবং সমর্থিত ব্রাউজারের address bar থেকে শনাক্ত করা domain দেখুন। ওয়েবসাইট শনাক্তকরণে Accessibility অনুমতি প্রয়োজন হতে পারে।
- **Shizuku ঐচ্ছিক মোড:** Shizuku চালু ও অনুমোদিত থাকলে সীমা অতিক্রমের পর অ্যাপ force-stop করার অতিরিক্ত ব্যবস্থা পাওয়া যায়।
- **ঐচ্ছিক Wi‑Fi বন্ধ:** Shizuku মোডে Wi‑Fi auto-off চালু করলে সীমা পার হওয়ার পর Wi‑Fi বন্ধ করার চেষ্টা করে।
- **ডার্ক/লাইট থিম:** নিজের পছন্দমতো থিম বেছে নিন।
- **গুরুত্বপূর্ণ সিস্টেম অ্যাপ সুরক্ষিত:** হোম লঞ্চার, Settings এবং প্রয়োজনীয় সিস্টেম প্যাকেজকে সীমা/ব্লক থেকে বাদ রাখে।
- **সব সীমা একসাথে রিসেট:** সংরক্ষিত সব অ্যাপ-সীমা সহজে মুছে ফেলুন।

## ⚙️ প্রথমবার সেটআপ

1. APK ইনস্টল করে অ্যাপ খুলুন।
2. **Usage Access** চালু করুন—এটি আজকের অ্যাপ ব্যবহারের সময় পড়তে লাগে।
3. সীমা বাস্তবে কার্যকর করতে **Accessibility Service** চালু করুন। এই সার্ভিস foreground অ্যাপ পরীক্ষা করে এবং সময়সীমা পার হলে Home screen দেখায়।
4. নির্ভরযোগ্য ব্যাকগ্রাউন্ড কাজের জন্য অ্যাপের **Battery Optimization** সেটিংসও পর্যালোচনা করুন।
5. অ্যাপ বেছে নিয়ে দৈনিক সীমা নির্ধারণ করুন। Shizuku-নির্ভর অতিরিক্ত সুবিধা চাইলে আলাদাভাবে Shizuku সেটআপ ও অনুমতি দিন—এটি বাধ্যতামূলক নয়।

> **গুরুত্বপূর্ণ:** Accessibility এবং Usage Access সংবেদনশীল Android অনুমতি। এগুলো চালু করলে অ্যাপ তার সময়সীমা ও প্রদর্শিত তথ্যের ফিচারগুলো চালাতে পারে। Android সংস্করণ/নির্মাতাভেদে আচরণ ভিন্ন হতে পারে। Wi‑Fi auto-off ও force-stop-এর জন্য Shizuku চলমান এবং অনুমোদিত থাকা প্রয়োজন।

## 🛠️ বিল্ড

এই রিপোজিটরির GitHub Actions workflow release variant তৈরি, সাইন ও signature যাচাই করে; APK-টি build artifact হিসেবে প্রকাশ করে। স্থায়ী signer ব্যবহারের জন্য repository-তে `ANDROID_KEYSTORE_BASE64`, `ANDROID_STORE_PASSWORD` এবং `ANDROID_KEY_PASSWORD` Actions secrets দিতে হবে। এই সেশনের GitHub সংযোগ দিয়ে repository secrets তৈরি করা যায়নি (GitHub API 403 দিয়েছে), তাই secrets না থাকলে workflow ওই রানটির জন্য অস্থায়ী signing certificate তৈরি করে build চালায়। **অস্থায়ী signer-এ তৈরি APK পরবর্তী build-এর APK দিয়ে আপডেট করা যাবে না**—স্থায়ী certificate secrets যোগ করলেই ভবিষ্যৎ release-এ একই signer থাকবে। কোনো private signing key রিপোজিটরিতে রাখা হয় না।

ম্যানুয়াল workflow run করলে signed APK GitHub Release-এ প্রকাশিত হয়। Source থেকে নিজে build করতে Android Studio/Android SDK, JDK 17 এবং Gradle 9.3.1 ব্যবহার করুন।

## 📦 Release ও build

- [সর্বশেষ GitHub Release](https://github.com/HasibApps/apk-07/releases/latest)
- [GitHub Actions build runs](https://github.com/HasibApps/apk-07/actions/workflows/build.yml)
- [APK download/copy পেজের source](docs/index.html) · [Pages URL](https://hasibapps.github.io/apk-07/) (repo owner-কে GitHub Pages সক্রিয় করতে হবে)

## 🔐 যাচাই

APK **GitHub Actions-এ তৈরি এবং release signing certificate দিয়ে সাইন করা** হয়। Android-এ ইনস্টল করার আগে source ও release run পর্যালোচনা করতে পারেন। Release পাতায় প্রকাশিত APK-এর signature ও checksum আপনার নিজের Android build-tools দিয়ে যাচাই করুন।
