# ᱠᱚᱢᱯᱟᱥ – Santali Compass

A Santali-first Android compass designed for older people: one large dial, the direction in big Santali
letters, and nothing else in the way. It works offline, asks for no permissions, and has no ads or
tracking.

![Five screens of the app: the compass in dark and light, calibration, how to use, and settings](docs/images/screens.png)

## This edition

| | |
|---|---|
| Languages in the app | Santali (first launch) and English |
| Git branch | `feature/santali` |
| Application id | `com.diksoochi.compass.santali` |
| Texts | `app/src/main/res/values-sat/strings.xml`, English in `app/src/main/res/values/strings.xml` |
| Fonts | Noto Sans Ol Chiki |

The directions use the everyday words ᱩᱛᱟᱹᱨ (north), ᱫᱟᱹᱠᱷᱤᱱ (south), ᱯᱩᱨᱩᱵᱽ (east) and ᱯᱟᱪᱷᱤᱢ (west), which
Campbell's Santali-English dictionary gives. Do not replace them with ᱮᱛᱚᱢ and ᱠᱚᱧᱮ: these also mean right and
left, and sources disagree about which of the two is north. Ol Chiki has no serif typeface, so the large words
are set in Noto Sans Ol Chiki too.

Every language is an app of its own, built from the same code on its own branch. The apps can be installed side
by side. All editions are listed in [docs/MULTILINGUAL_ARCHITECTURE.md](docs/MULTILINGUAL_ARCHITECTURE.md),
which also explains how to add one.

- [What the app does](#what-the-app-does)
- [Requirements](#requirements)
- [Build and install](#build-and-install)
- [Test](#test)
- [Find your way around the code](#find-your-way-around-the-code)
- [Work on the project](#work-on-the-project)
- [If something does not work](#if-something-does-not-work)
- [Privacy](#privacy)
- [Licences](#licences)

## What the app does

- **Shows the direction in words.** The name of one of eight directions in very large letters, with the same word
  in the other language below.
- **Shows a dial** whose gold needle always points north, and the heading in whole degrees.
- **Says how far the reading can be trusted**: good, medium or low accuracy, calibration needed, or a magnet
  nearby. Tapping the message opens the calibration screen.
- **Never invents a direction.** Without a reading there is no needle, and a message says why.
- **Helps with calibration** by showing the figure-of-8 movement together with the live sensor status.
- **Explains itself** in six short tips with pictures.
- **Settings:** language, screen colour (dark at first; light or the same as the phone on request), a gentle
  vibration and an optional sound when the direction changes.

It shows magnetic north. True north would need the phone's location, and with it a permission.

## Requirements

To run the app: a phone or tablet with Android 8.0 or newer and a magnetic sensor. Most phones have one;
some low-priced ones do not, and the app then says so.

To build it, a recent Android Studio is enough. The project has been developed with 2026.2.3.

| Tool | Version |
|---|---|
| Git | 2.30 or newer, because the repository uses SHA-256 |
| JDK | 17 or newer; Android Studio brings one |
| Gradle | 9.9.4, downloaded by the wrapper |
| Android Gradle Plugin | 9.5.3 |
| Kotlin | 2.5.0 |
| Compose BOM | 2026.09.00, held back on purpose because later ones need compile SDK 37.1 |
| Compile and target SDK | 37 |
| Oldest Android | 8.0 (API 26) |

All other versions are in [gradle/libs.versions.toml](gradle/libs.versions.toml).

## Build and install

**Get the code:**

```sh
git clone https://github.com/PavanSingerReddy/Compass-App-Android.git
cd Compass-App-Android
git switch feature/hindi    # only for another language; without this you have the Telugu app
```

[All languages and their branches](docs/MULTILINGUAL_ARCHITECTURE.md#editions-and-branches)

**In Android Studio:** open the project folder, wait for the Gradle sync, choose a phone and press Run.

**In a terminal:**

```sh
./gradlew assembleRelease   # app/build/outputs/apk/release/app-release.apk, about 1.5 MB, fast
./gradlew assembleDebug     # app/build/outputs/apk/debug/app-debug.apk, about 13 MB, slower to run
```

If Gradle cannot find the Android SDK, open the project once in Android Studio, or create `local.properties` with
`sdk.dir=/path/to/Android/sdk`.

**On a phone:** switch on USB debugging, connect it, and run:

```sh
adb install -r app/build/outputs/apk/release/app-release.apk
```

You can also copy the APK to the phone and tap it. Use the release build for everyday use.

### Sign with your own key

Release builds are signed with the debug key of your computer unless there is a `keystore.properties` file in the
project root:

```properties
storeFile=my-release-key.jks
storePassword=…
keyAlias=…
keyPassword=…
```

The path is relative to the project root. Git ignores this file and all keystores. Use your own key before you
publish the app, and keep a copy of it: Android installs an update only if it is signed with the same key as the
installed app.

## Test

```sh
./gradlew testDebugUnitTest lintDebug    # no phone needed
./gradlew connectedDebugAndroidTest      # phone or emulator, lying still
```

Lint reports one warning, about the Compose BOM that is held back on purpose.

To turn an emulator by hand, lay it flat and set the magnetic field:

```sh
adb emu sensor set acceleration 0:0:9.81
adb emu sensor set magnetic-field 0:38:-18     # north
adb emu sensor set magnetic-field -38:0:-18    # east
adb emu sensor set magnetic-field 0:-38:-18    # south
adb emu sensor set magnetic-field 38:0:-18     # west
adb emu sensor set magnetic-field 0:150:-18    # a magnet nearby
```

An emulator shows that the app works, not how accurate a phone is. Before a release, compare the app with a known
direction on a real phone. [ARCHITECTURE.md](ARCHITECTURE.md#tests) lists what each test covers.

## Find your way around the code

```
app/src/main/java/com/diksoochi/compass/
├── core/      maths: angles, smoothing, tilt, accuracy
├── sensor/    phone sensors → stream of readings
├── data/      settings and languages
└── ui/        screens, dial, theme, language switching
app/src/main/res/      texts, fonts, icons
app/src/test/          tests that run on the computer
app/src/androidTest/   tests that run on a phone
docs/                  guide to languages and branches
```

Good places to start reading:

1. [ARCHITECTURE.md](ARCHITECTURE.md): how everything works, why it is built this way, and a list of all files.
2. [CompassViewModel.kt](app/src/main/java/com/diksoochi/compass/ui/compass/CompassViewModel.kt): the point where
   sensor readings become what the screen shows.
3. [CompassScreen.kt](app/src/main/java/com/diksoochi/compass/ui/compass/CompassScreen.kt): the main screen.

## Work on the project

- `feature/telugu` is the default branch. There is no `main`.
- Work that concerns every language is done on `feature/telugu` and then
  [merged into the other branches](docs/MULTILINGUAL_ARCHITECTURE.md#share-improvements-between-branches).
- Texts are never written in Kotlin. Every new text is needed in English and in the app's own language.
- Run the tests before you commit.
- [How to make common changes](ARCHITECTURE.md#how-to-make-common-changes) has recipes for settings, screens,
  texts and more.

**The documents belong to the code.** Whoever changes the project also updates this file and `ARCHITECTURE.md`, in
the same commit. Three things help with that:

| | Works for |
|---|---|
| [AGENTS.md](AGENTS.md) tells AI assistants to do this by themselves, and which part belongs to which change | Tools that read `AGENTS.md`, such as Codex, Cursor and Gemini in Android Studio. `CLAUDE.md`, `.gemini/settings.json` and `.github/copilot-instructions.md` lead Claude Code, Gemini CLI and GitHub Copilot to it |
| A check when the assistant finishes: if the code changed and the documents did not, it is sent back once | Claude Code (`.claude/settings.json`) |
| `DocumentationTest` fails if a file, link, version, tuning value or app name in the documents is out of date | Everyone who runs the unit tests |

## If something does not work

| Problem | Solution |
|---|---|
| The direction is wrong | Move away from metal and magnets, take off a magnetic cover, and move the phone in a figure of 8 four or five times |
| "Sensor unavailable" | The phone has no magnetic sensor. No app can show directions on it |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | The installed app was signed with another key. Uninstall it first; its settings are lost |
| "SDK location not found" | See [Build and install](#build-and-install) |
| Gradle asks for a missing SDK platform | Install Android SDK Platform 37 in Android Studio's SDK Manager |
| `DocumentationTest` fails | Its message names the file, link, value or name to correct |

## Privacy

No permissions, no internet, no accounts, no ads, no analytics. The four settings are stored on the phone only and
are excluded from backups. [ARCHITECTURE.md](ARCHITECTURE.md#privacy) has the details.

## Licences

- Fonts: SIL Open Font License 1.1, see `app/src/main/assets/licenses/`.
- Icons: Material Symbols, Apache License 2.0.
