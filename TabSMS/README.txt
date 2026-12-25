TAB SMS — CODEMAGIC-READY ANDROID PROJECT
==========================================

TARGET DEVICE
Samsung Galaxy Tab E 8.0, model SM-T377A; Android 7.1 Nougat (API 25).

PROJECT CONFIGURATION
Language: Java
Minimum Android: API 23 (Android 6.0)
Target Android: API 25 (Android 7.1)
Compile SDK: API 33
Android Gradle Plugin: 7.4.2
Java compatibility: 8
Codemagic build JDK: 17
Gradle build version: 7.5.1 (downloaded by the workflow)
Application ID: com.example.tabsms

WHAT IS INCLUDED
- codemagic.yaml at the project root
- Native Android Java source
- Android manifest and SMS intent declarations
- Runtime SMS permission requests
- Default SMS application request
- SMS inbox listing
- Compose/send SMS
- SMS delivery and sent-result receivers
- WAP push receiver declaration for default SMS-app eligibility

BUILD WITH CODEMAGIC
1. Extract this ZIP.
2. Create a new GitHub repository (for example: tabsms-android).
3. Upload the CONTENTS of this folder to the repository root.
   IMPORTANT: codemagic.yaml must be at the repository root, not inside
   an extra nested TabSMS folder.
4. Sign in to https://codemagic.io/ and connect your GitHub account.
5. Add the tabsms-android repository as an application.
6. Select the branch containing codemagic.yaml.
7. Start the "Tab SMS - Android APK" workflow.
8. When the build succeeds, open Artifacts and download app-debug.apk.

The workflow downloads Gradle 7.5.1, then runs:
    gradle --no-daemon --stacktrace clean assembleDebug

The debug APK is automatically signed with Android's debug signing key and
can be installed for testing. It is not a Play Store release build.

INSTALL ON THE TABLET
1. Copy app-debug.apk to the SM-T377A.
2. Open the APK using My Files.
3. If prompted, allow installation from that source.
4. Install and launch Tab SMS.
5. Grant SMS permissions and accept the prompt to make Tab SMS the default
   SMS application.

IMPORTANT LIMITATIONS
- This is an initial SMS-only starter project, not a production-ready
  messaging application.
- MMS decoding/downloading is not implemented. The WAP push receiver is
  declared so the app has the required Android default-SMS-app component.
- The inbox currently lists individual SMS records rather than presenting
  a fully threaded chat-bubble conversation screen.
- Contact picker, search, notifications, multi-SIM selection, and robust
  multipart-message status aggregation are not included yet.
- Sending requires a working SIM, cellular signal, and carrier SMS service.
  Wi-Fi alone cannot send ordinary carrier SMS.
- Confirm Android version under Settings > About tablet before installation.
- Do not publish this starter build or use it for sensitive messaging until
  it has been fully tested and reviewed.

BUILD TROUBLESHOOTING
The workflow downloads its own Gradle 7.5.1 distribution. It requires the
build machine to have internet access. If Android SDK Platform 33 is missing,
install Android SDK Platform 33 in the Codemagic build environment.
