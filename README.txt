WEBSITE AUTO TESTER — ANDROID SOURCE PROJECT

What this app does
- Checks whether an HTTPS website responds.
- Uses HTTP HEAD requests where supported, with a tiny ranged GET fallback.
- Shows HTTP response code, response time, check count, and next-check countdown.
- Default interval is 30 seconds; allowed interval is 15–3600 seconds.
- Start and Stop controls.

Important limitation
This is an availability monitor, not a page-view generator. It does not open/render the site in a browser and does not create genuine visitors, pageviews, or ad impressions. Do not use automated checks to manipulate analytics or advertising metrics.

Build an APK
1. Install Android Studio on a computer.
2. Extract this ZIP.
3. In Android Studio choose File > Open and select the extracted WebsiteAutoTester folder.
4. Allow Gradle sync. If prompted, install Android SDK Platform 35 and use JDK 17.
5. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
6. Android Studio will show the APK location (usually app/build/outputs/apk/debug/app-debug.apk).

Usage
1. Install the APK on your Android phone.
2. Enter your own website's full HTTPS URL, e.g. https://example.com.
3. Set the interval (30 seconds by default).
4. Tap Start monitoring. Tap Stop to end.

Notes
- Monitoring runs while the app is open. Android can pause work if the app is backgrounded or the phone sleeps.
- The app needs internet permission.
- Only monitor websites you own or have permission to test.

BUILD APK WITHOUT A PC (CLOUD BUILD)
This project includes a GitHub Actions workflow at .github/workflows/android.yml.
1. On your phone, create a GitHub account or sign in at github.com.
2. Create a new public or private repository.
3. Upload the extracted project files, keeping the .github/workflows/android.yml path.
4. Open the repository's Actions tab.
5. Select "Build Android APK" and tap "Run workflow".
6. When it finishes, open the workflow run and download the artifact named WebsiteAutoTester-debug-apk.
7. Extract the downloaded artifact ZIP and install app-debug.apk. Android may ask you to allow installs from that browser/files app.
Note: Cloud builds require internet and a GitHub account. GitHub may change its interface; use the repository website in your phone browser and enable Desktop site if needed.
