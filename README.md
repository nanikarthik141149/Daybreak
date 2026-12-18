# Daybreak

Daybreak helps you keep social apps out of study and work hours. Set a weekly schedule or start a focus timer for 1 minute to 24 hours. Opening a selected app during a block returns you to the Android Home screen with a short, rotating reflection.

## Screenshots

| Weekly schedule | Custom duration | Active session |
| :---: | :---: | :---: |
| ![Weekdays selected from 09:00 to 17:00](screenshots/schedule.png) | ![Setting a 45-minute focus session](screenshots/custom.png) | ![Countdown with 24 minutes and 52 seconds remaining](screenshots/timer.png) |

Rendered from the Daybreak 1.3 Android views in Robolectric with sample settings. Appearance varies by device.

## Set up

1. Install Daybreak on Android 8 or newer.
2. Open **Choose blocked apps**. Check the selection and save any changes. Social apps, including some messengers and video apps, are selected by default.
3. Tap **Enable protection** and review the Accessibility disclosure. Enable Daybreak in Android settings if you agree.
4. Try a one-minute custom focus session, then open a selected app. Check that access resumes when the timer ends.

Quick focus and the weekly schedule run independently. A Monday block from 22:00 to 02:00 ends Tuesday morning.

## Privacy and limits

Daybreak uses an Accessibility service to identify app window changes, return Home and display a brief reminder. It does not request screen content, usage history or internet access. App selections and timer settings stay on the device.

The default list combines known package names with Android’s social category. Some apps require manual selection. The service does not filter websites or suppress notifications. Blocking depends on Accessibility remaining enabled. Device behavior may vary.

## Build from source

Use JDK 17, the included Gradle 8.9 wrapper, Android SDK Platform 35 and Build Tools 35.0.0. Configure ANDROID_HOME or set sdk.dir in local.properties. Run the following from the repository root.

    ./gradlew :app:assembleDebug

On Windows, use `gradlew.bat :app:assembleDebug`. The debug APK appears in app/build/outputs/apk/debug/. A local debug build uses a different signing key from the privately signed APK. Use a test device or emulator to avoid replacing an existing installation.

## Run the Java checks

    mkdir -p build/tests
    javac -d build/tests app/src/main/java/app/daybreak/study/Plan.java app/src/main/java/app/daybreak/study/Policy.java tests/Test.java
    java -cp build/tests app.daybreak.study.Test

These checks cover weekly schedules, overnight boundaries, duration validation, timers and app selection. Test Accessibility behavior separately on Android.
