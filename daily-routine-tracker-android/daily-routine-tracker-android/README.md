# Daily Routine Tracker for Android (Kotlin)

This is a native Android app written in **Kotlin**. It wraps your Daily Routine Tracker website in a
fast, full-screen app with a launcher icon, splash screen, back-button support, pull to refresh, an
offline screen, and native sharing for exports and your shopping list. Your account and data are the
same as on the website, and the app updates itself whenever you update the site.

The web address it opens is set in `app/build.gradle.kts` (`START_URL`). Change it there if you
move to your own domain (for example `https://dailyroutinetracker.com/app.html`), and update the
`host` in `app/src/main/AndroidManifest.xml` too.

## Get the APK without installing anything (GitHub, free)

1. Create a free account at github.com and press **New repository** (private is fine).
2. Upload everything from this folder. On the repository page choose **Add file > Upload files**
   and drag in the files and folders. Make sure the hidden `.github` folder goes up too. If it does
   not, press **Add file > Create new file**, type `.github/workflows/build-apk.yml` as the name and
   paste in the contents of that file.
3. Open the **Actions** tab. The build starts by itself after the upload. If not, pick
   **Build Android APK** and press **Run workflow**.
4. After about 5 to 10 minutes, open the finished run and download **daily-routine-tracker-apk**
   from the Artifacts list. Unzip it to get `app-debug.apk`.
5. If the run shows a red cross, open it, copy the error message, and send it to me. I will fix it.

## Install it on your phone

1. Send `app-debug.apk` to your phone (Google Drive, email to yourself, or a USB cable).
2. Open the file on the phone. When Android asks, allow **Install unknown apps** for the app you
   opened it with.
3. If Play Protect warns about an unknown app, choose **Install anyway**. It is your own app.
4. Open **Daily Routine** from your home screen and sign in with your username.

## Put a download button on your website

1. Rename the file to `daily-routine-tracker.apk`.
2. Copy it into your website folder at `public/downloads/`.
3. Deploy the site again. The **Android app (APK)** button appears on your landing page by itself.

## Build it yourself with Android Studio (optional)

1. Install Android Studio and choose **Open**, then pick this folder.
2. Wait for the sync to finish, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
3. The file is at `app/build/outputs/apk/debug/app-debug.apk`.

## Good to know

- **Google sign-in** is hidden inside the app because Google does not allow it in embedded
  browsers. Username sign-in and guest mode work. If your account has Google linked, sign in on the
  website with Google and use your username here.
- **Play Store:** this debug build installs directly on phones. To publish on Google Play you need a
  signed release build and a one-time developer fee. I can help with that when you are ready.
- **iPhone:** Kotlin apps run on Android only. iPhone users install the website from Safari with
  Share > Add to Home Screen.
