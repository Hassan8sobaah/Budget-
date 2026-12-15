# My Budget | Phase 1

Native, offline Android personal budget manager. Kotlin, Compose Material 3, Hilt, Room, Flow. Monetary amounts are integer laari to avoid floating-point storage errors. No INTERNET permission, accounts, advertising, or backup.

## Build
1. Open this folder in Android Studio (JDK 17, Android SDK platform 35).
2. Allow Gradle to sync and download dependencies, then Run on an Android 8.0+ device or emulator.
3. From the command line, with Gradle installed: `gradle :app:assembleDebug` and `gradle :app:testDebugUnitTest`. This archive does not include the Gradle wrapper; Android Studio can configure Gradle.

## Phase 1 test checklist
- Set budget to 1,000.00 MVR using the top chip.
- Add 200.00 MVR for Food; verify spent, remaining, average, recommended, category and recent spending update.
- Edit or delete the transaction; verify the values recalculate.
- Enter 1,250.00, reject 0 and invalid fractions, verify month-end and leap-year unit tests.
- Rotate device and switch between light and dark system appearance.

## Scope limitations
This is **Phase 1 source**, not a tested APK. No Android SDK/Gradle build environment was available to compile it here. SMS, bill scanning, price search, reports, rollover and alerts are deliberately deferred. Chart is an initial Canvas implementation; labels and accessibility polishing are Phase 5. Date entry is text-based in this first phase. Room schema version is 1; future versions must add explicit migrations. Budget month currently follows app launch time, and reopening is needed after midnight for month change. Android Studio may request dependency updates.

## Future SMS testing (Phase 2)
Use the in-app paste-and-test screen before enabling SMS permissions. In Android Emulator use Extended controls > Phone > SMS to send a simulated payment. No SMS permissions are requested in Phase 1.
