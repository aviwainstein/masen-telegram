# KosherGram — טלגרם מסונן

גרסה לא רשמית ומסוננת של Telegram לאנדרואיד, המבוססת על קוד המקור הרשמי והפתוח של Telegram Android (גרסה 13.4.6). הריפו הזה מכיל את **הקוד המלא** עם שינויי הסינון. האפליקציה אינה קשורה לטלגרם ואינה מאושרת על ידה.

שם החבילה: `com.avi.koshergram.web`. האפליקציה נקראה בעבר MasenGram; בגלל שינוי שם החבילה נדרשת התקנה נקייה והתחברות מחדש לטלגרם (אי אפשר לעדכן על גבי ההתקנה הישנה).

![לוגו](assets/logo-original.jpg)

## מה מסונן

- **חיפוש בעייתי חסום**: שאילתות חיפוש גלובלי, חיפוש בשרת וחיפוש האשטאג/פוסטים ציבוריים שמכילות מילים מהרשימה החסומה (202 מילים בעברית, אנגלית, ערבית, רוסית ועוד, כולל נרמול והתחמקויות כמו s3x) נחסמות לפני שליחה לשרת — לא מופיעות תוצאות. הלוגיקה ב־`TMessagesProj/src/main/java/org/telegram/messenger/KosherFilter.java`.
- **אין תגובות לערוצים**: כפתור התגובות בערוצים מוסתר, פתיחת דיון לערוץ שידור חסומה, וקישורים עמוקים לתגובות (`comment=`) אינם פותחים דיון.

מגבלה ידועה: קבוצת דיון מקושרת שהמשתמש כבר חבר בה עדיין נגישה ישירות כצ'אט קבוצתי רגיל מרשימת הצ'אטים; החסימה היא על הכניסה לתגובות מתוך הערוץ.

## בנייה

שכפלו עם תתי־מודולים (`git clone --recursive`), הגדירו מפתחות Telegram API משלכם (my.telegram.org) ב־`BuildVars.java`, מפתח חתימה משלכם במקום ה־`release.keystore` הדמה, ו־`google-services.json` משלכם, ובנו את יעד ה־standalone ל־arm64. דרישות: JDK 17, Android SDK platform 36, build-tools 36.0.0, CMake 3.22.1, NDK 27.2.12479018.

## רישיון

קוד המקור של טלגרם מופץ תחת GPL; שינויי KosherGram מופצים באותם תנאים. שם KosherGram והלוגו שייכים לאבי ויינשטיין.

---

## Telegram messenger for Android

[Telegram](https://telegram.org) is a messaging app with a focus on speed and security. It’s superfast, simple and free.
This repo contains the official source code for [Telegram App for Android](https://play.google.com/store/apps/details?id=org.telegram.messenger).

## Creating your Telegram Application

We welcome all developers to use our API and source code to create applications on our platform.
There are several things we require from **all developers** for the moment.

1. [**Obtain your own api_id**](https://core.telegram.org/api/obtaining_api_id) for your application.
2. Please **do not** use the name Telegram for your app — or make sure your users understand that it is unofficial.
3. Kindly **do not** use our standard logo (white paper plane in a blue circle) as your app's logo.
3. Please study our [**security guidelines**](https://core.telegram.org/mtproto/security_guidelines) and take good care of your users' data and privacy.
4. Please remember to publish **your** code too in order to comply with the licences.

### API, Protocol documentation

Telegram API manuals: https://core.telegram.org/api

MTproto protocol manuals: https://core.telegram.org/mtproto

### Compilation Guide

**Note**: In order to support [reproducible builds](https://core.telegram.org/reproducible-builds), this repo contains dummy release.keystore,  google-services.json and filled variables inside BuildVars.java. Before publishing your own APKs please make sure to replace all these files with your own.

You will require Android Studio 2025.1.4, Android NDK 27.2.12479018 and Android SDK 36.

1. Clone the Telegram source code with its submodules:
   ```bash
   git clone --recursive --shallow-submodules https://github.com/DrKLO/Telegram.git Telegram
   ```
   In case you forgot the `--recursive` flag, change to the `Telegram` directory and run:
   ```bash
   git submodule init && git submodule update --init --recursive --depth=1
   ```
2. Copy your release.keystore into TMessagesProj/config
3. Fill out RELEASE_KEY_PASSWORD, RELEASE_KEY_ALIAS, RELEASE_STORE_PASSWORD in gradle.properties to access your  release.keystore
4.  Go to https://console.firebase.google.com/, create two android apps with application IDs org.telegram.messenger and org.telegram.messenger.beta, turn on firebase messaging and download google-services.json, which should be copied to the same folder as TMessagesProj.
5. Open the project in the Studio (note that it should be opened, NOT imported).
6. Fill out values in TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java – there’s a link for each of the variables showing where and which data to obtain.
7. You are ready to compile Telegram.

### Localization

We moved all translations to https://translations.telegram.org/en/android/. Please use it.
