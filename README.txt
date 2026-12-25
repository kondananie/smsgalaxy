TABSMS 2.0 — MODERN ANDROID SMS MESSENGER
========================================

TARGET DEVICE
Samsung Galaxy Tab E 8.0 SM-T377A, Android 7.1 Nougat (API 25).
The project uses Java and a native Android UI. Minimum API 23, target API 25,
compile SDK 33. No AppCompat/Material dependency is required.

WHAT'S NEW IN THIS UPDATE
- Refreshed modern inbox with contact names, initials avatars and message previews.
- Conversation grouping: one row per sender/recipient, newest conversation first.
- Search by contact name, phone number or latest message preview.
- All messages / Unread filters and unread counters.
- Long-press a conversation to mark it read or delete it.
- Conversation screen with incoming/outgoing chat bubbles and timestamps.
- Reply from the conversation screen; multipart SMS is supported.
- New incoming SMS is saved to the Android SMS provider and triggers a notification.
- Light/dark appearance setting, persisted between launches.
- Updated composer and tablet-friendly spacing.
- Codemagic YAML included at the repository root.

SMS / ANDROID NOTES
- Set TabSMS as the default SMS application when prompted. This is required by
  Android to receive and manage SMS and write to the SMS provider.
- Grant SMS and Contacts permissions when requested.
- A working SIM, carrier SMS plan/airtime and cellular coverage are required.
  Wi-Fi alone cannot send ordinary carrier SMS.
- Delivery receipts depend on carrier support. A successful send callback means
  the network accepted the message, not necessarily that the recipient handset
  received it.
- MMS content/download, group MMS, multi-SIM selection, scheduled SMS, spam
  classification and cloud backup are not implemented in this build.
- This is a development build. Test thoroughly before using it as your primary
  SMS application. The default SMS app handles private message data.

BUILD WITH CODEMAGIC
1. Extract this ZIP.
2. Upload the CONTENTS of the extracted folder to the root of a GitHub repository.
   Do not put codemagic.yaml inside an extra nested folder.
3. In Codemagic, add the GitHub repository and select the branch.
4. Click Check for configuration file.
5. Select the "TabSMS Modern Android APK" workflow and start the build.
6. Download app-debug.apk from Artifacts after a successful build.

The workflow installs Gradle 7.5.1, ensures Android SDK Platform 33 and
Build Tools 33.0.2 are installed, and runs clean assembleDebug. The output is a
debug-signed APK for testing, not a Play Store release APK.

LOCAL BUILD (if Android SDK 33 and Java 17 are installed)
- Install Gradle 7.5.1.
- Create local.properties containing sdk.dir=/path/to/Android/Sdk.
- Run: gradle clean assembleDebug

INSTALL ON THE TABLET
1. Copy app-debug.apk to the tablet.
2. Open it with My Files and allow installation from that source if prompted.
3. Install and launch TabSMS.
4. Grant requested permissions and accept the default SMS app prompt.
5. Send a test message to a number you control and test receiving a reply.

PACKAGE
Application ID: com.example.tabsms
Version: 2.0 (versionCode 2)
