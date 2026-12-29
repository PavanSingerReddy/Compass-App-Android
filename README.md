# दिशासूचक – Hindi Compass

A Hindi-first Android compass designed for older users: one large dial, the direction in big Hindi
letters, and nothing else in the way. It works offline, asks for no permissions, and has no ads or
tracking.

## Build

Open the folder in Android Studio, or from a terminal:

```sh
./gradlew assembleDebug              # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease            # app/build/outputs/apk/release/app-release.apk (small, fast)
./gradlew testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest  # needs a phone or emulator that is lying still
```

The release build is signed with the debug key unless a `keystore.properties` file exists in the
project root (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Use your own key before
publishing. Android only installs an update that is signed with the same key as the installed app.

Requires Android 8.0 (API 26) or newer.

## How it works

| Package  | Responsibility |
|----------|----------------|
| `core`   | Pure, unit-tested maths: angles, directions, smoothing, tilt handling, accuracy, magnet detection |
| `sensor` | `AndroidCompassSource` turns the hardware sensors into a flow of readings |
| `data`   | Settings, stored on the phone |
| `ui`     | Compose screens, the dial, theme and illustrations |

- **Sensors:** the rotation vector is used when present, otherwise accelerometer + magnetometer. They
  run only while a screen that needs them is visible.
- **Honesty:** without a real reading there is no needle. A missing or silent sensor, low accuracy and
  nearby magnets are each explained in words.
- **North:** the dial shows magnetic north. True north would need the phone's location.
- **Language:** the choice is made inside the app and does not follow the phone's language. All texts are
  in resources: Hindi in `res/values-hi`, Telugu in `res/values-te`, English, the fallback, in
  `res/values`.

This is the Hindi edition of దిక్సూచి (Diksoochi), the Telugu compass on the `main` branch. It has its own
application id, so both can be installed on one phone. Other languages are developed on their own
branches from the same code: see [docs/MULTILINGUAL_ARCHITECTURE.md](docs/MULTILINGUAL_ARCHITECTURE.md).

Compose is held at BOM 2026.09.00 because newer versions need compile SDK 37.1.

## Licences

Noto Sans and Noto Serif for Devanagari and Telugu: SIL Open Font License 1.1 (`app/src/main/assets/licenses`).
Icons: Material Symbols, Apache License 2.0.
