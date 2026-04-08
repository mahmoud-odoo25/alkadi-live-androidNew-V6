# Al-Kadi Live Android App

Clean Android Studio project for Al-Kadi Live.

## What is included
- Proper Android Gradle project structure
- WebView wrapper for Odoo
- Al-Kadi branding in the header
- Al-Kadi blue launcher background
- Pull-to-refresh adjusted to avoid refresh while the page is scrolled
- GitHub Actions workflow to build a debug APK

## Default Odoo URL
The default URL is currently set in `app/build.gradle`:

```gradle
buildConfigField "String", "ODOO_BASE_URL", "\"https://bv-alkadi.odoo.com/odoo\""
```

You can also change the server URL inside the app from the toolbar menu.

## Upload to GitHub correctly
When creating a new repository through the GitHub web interface, extract this ZIP first and upload the **folder contents** so the structure stays intact.

You should see this at the root of the repo:

```text
.github/
app/
build.gradle
gradle.properties
gradlew
settings.gradle
```

## Build on GitHub
After upload:
1. Open **Actions**
2. Run **Build Android APK** or wait for the automatic run
3. Download the APK from **Artifacts**


## GitHub Actions note
This repo includes the full Android source tree and workflow. The original source package did not include `gradle/wrapper/gradle-wrapper.jar`, so it is still missing here. Add the real wrapper JAR from Android Studio or a local Gradle wrapper generation before running CI.


## Latest UI update
- Updated header logo image with centered version provided by user.
- Increased header logo container to 60dp and toolbar min height to 72dp.
- Footer branding remains at bottom.
