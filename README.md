# CYBER-TRAFFIC LK

Android website monitoring companion app.

## Features
- Website response-time checks
- Website transfer-rate estimate (bytes received / elapsed time)
- Optional active visitor counter endpoint
- Dark monitoring dashboard

## Important limitation
An APK alone cannot know how many people are visiting a website. To show real active visitors, add the tracking integration described in `website-tracker/README.md` to the website and provide a server-side endpoint. This project does not create hosting or a remote database.

## Build APK
Push to `main` or run the **Build Android APK** workflow in GitHub Actions. Download the generated debug APK from the workflow artifacts.

## Build locally
Open this repository in Android Studio (JDK 17), then run `gradle assembleDebug`.
