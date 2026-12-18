# UniCounter

UniCounter is a native Android app for organizing customizable counters into projects. The interface is in Russian, and all data is stored locally on the device.

## Features

- Unlimited projects and counters.
- Configurable minimum and maximum values; new counters range from 0 to infinity.
- Optional reset button targeting the initial, minimum, maximum, or a custom value.
- Unlimited custom step buttons with positive or negative increments and configurable white icons.
- Conditional counter colors and sound effects using `>`, `≥`, `<`, `≤`, and `=` comparisons.
- Project-level color palettes and default counter images.
- Counter-level names, images, and fonts.
- Animated values, condition colors, and screen transitions.
- Local persistence with Room, including cascade deletion of counters with their project.
- Spiral-plus application icon and a dark Material 3 interface.

## Requirements

- JDK 17.
- Android SDK Platform 35.
- Android 8.0 (API 26) or newer on the target device.

The Gradle wrapper downloads the required Gradle version automatically. Android Studio can use its configured SDK, or `local.properties` can contain an `sdk.dir` path.

## Build

From the project root:

```bash
./gradlew assembleDebug
./gradlew lintDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

To install it on a connected device:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Release

The current release is **1.0.0** (`versionCode 1`). Build it with:

```bash
./gradlew clean assembleRelease lintRelease
```

Release artifacts are written to `app/build/outputs/apk/release/`.

For a signed installable release, place your private keystore in the project root and create `keystore.properties`:

```properties
storeFile=my-release-key.jks
keyAlias=your_alias
storePassword=your_keystore_password
keyPassword=your_key_password
```

The signed APK is generated as `app/build/outputs/apk/release/app-release.apk`. Without this file, Gradle produces an unsigned APK that Android cannot install. Both `keystore.properties` and keystores are excluded from version control.

## Usage

1. Create a project and choose its color and default counter image.
2. Open the project and add a counter.
3. Set the counter name, limits, initial value, appearance, reset behavior, step buttons, and formatting conditions.
4. Use the square `-` and `+` buttons for unit changes, or custom buttons for other steps.

## Technology

- Kotlin 2.0
- Jetpack Compose and Material 3
- Room
- Navigation Compose
- Kotlinx Serialization
- Coroutines and Flow

## License

UniCounter is distributed under the [GNU General Public License v3.0](LICENSE).
