# Architecture

How the compass works inside, written for a developer who has never seen this code. For what the app does and
how to build it, start with [README.md](README.md).

This document is the same on every language branch. Where languages differ, it says "the app's own language":
Telugu on `feature/telugu`, Hindi on `feature/hindi`, and so on.

- [The idea in one minute](#the-idea-in-one-minute)
- [Layers](#layers)
- [What happens when the app starts](#what-happens-when-the-app-starts)
- [From magnetic field to needle](#from-magnetic-field-to-needle)
- [What the app says when it cannot be sure](#what-the-app-says-when-it-cannot-be-sure)
- [Screens](#screens)
- [The dial](#the-dial)
- [Settings](#settings)
- [Languages and editions](#languages-and-editions)
- [Theme and text](#theme-and-text)
- [Accessibility](#accessibility)
- [Build](#build)
- [Privacy](#privacy)
- [Tests](#tests)
- [Decisions and their reasons](#decisions-and-their-reasons)
- [Known limits](#known-limits)
- [How to make common changes](#how-to-make-common-changes)
- [File index](#file-index)

## The idea in one minute

The app answers one question: *which way am I facing?* It is made for older people, so three rules shape
nearly every part of the code:

1. **The direction is a word.** "Northeast" in large letters of the reader's own language comes first, the
   dial second, the number third.
2. **Nothing is made up.** If the phone cannot measure a direction, there is no needle, and the app explains
   in words what is wrong and what to do.
3. **Nothing else is in the way.** No permissions, internet, accounts, ads or settings beyond the few that
   help.

Technically it is a single-activity app in Kotlin and Jetpack Compose with one Gradle module, `:app`, no
dependency injection framework and no backend. The Kotlin code is about 3,400 lines long, without the tests.

## Layers

```
            ┌──────────────────────────────────────────────────────────┐
  ui/       │ screens, dial, theme, navigation, language               │
            │ CompassViewModel, SettingsViewModel                      │
            └──────────┬───────────────────────────────────┬───────────┘
                       │ Flow<CompassReading>              │ Flow<AppSettings>
            ┌──────────┴───────────┐            ┌──────────┴───────────┐
  sensor/   │ AndroidCompassSource │     data/  │ SettingsRepository   │
            │ (hardware sensors)   │            │ (DataStore on phone) │
            └──────────┬───────────┘            └──────────────────────┘
                       │ calls
            ┌──────────┴───────────┐
  core/     │ angles, smoothing,   │
            │ accuracy, directions │
            └──────────────────────┘
```

| Package | Contains | May use |
|---|---|---|
| `core` | Maths without screens or text. Pure functions and small stateful filters, all unit-tested. The only Android it touches are the `SENSOR_STATUS_*` constants. | nothing |
| `sensor` | Turns the hardware sensors into a flow of `CompassReading`. | `core` |
| `data` | The user's choices, the app's languages, and storage. | nothing |
| `ui` | Everything visible. | all of the above |

`core` and `sensor` never deal with words. They produce degrees and a `CompassDirection`, and only the
screens turn those into text. That is why the same engine serves every language.

All code is in `app/src/main/java/com/diksoochi/compass/`. The [file index](#file-index) lists every file.

## What happens when the app starts

1. Android creates `DiksoochiApp`. It owns the two long-lived objects, `compassSource` and
   `settingsRepository`, and creates each when it is first needed. This is all the dependency injection there
   is.
2. `MainActivity` shows the splash screen and starts reading the stored settings. The splash screen stays
   until they are there, because otherwise the wrong language or theme would flash.
3. The activity then builds the interface from the outside in:

   ```
   ProvideAppLanguage      chosen language for every text below
     DiksoochiTheme        colours and fonts for that language
       AppNavigation       five screens
   ```

4. The compass screen starts to collect `CompassViewModel.uiState`. That alone switches the sensors on.

Both view models belong to the activity, so all screens share them. The calibration screen therefore shows the
same live sensor state as the compass, without a second sensor connection.

## From magnetic field to needle

This is the heart of the app. One sensor event travels like this:

```
sensor event ─► rotation matrix ─► HeadingCalculator ─► CircularSmoother ─► CompassReading.Heading
                                                                                   │
                                        CompassViewModel ◄─────────────────────────┘
                                          │            │
           headingDegrees (continuous) ◄──┘            └──► uiState (whole degrees, name, status)
                     │                                                  │
       rememberDialHeading: spring ─► dial                   text, status card, vibration, sound
```

### 1. Choosing sensors

`AndroidCompassSource.readings()` is a cold flow: sensors are registered when somebody collects it and
unregistered when nobody does.

- **Rotation vector**, when the phone has it. Android combines gyroscope, accelerometer and magnetometer for
  this sensor, so it is steady and quick.
- **Accelerometer and magnetometer** as the fallback. Both are low-pass filtered (`VECTOR_BLEND`) and combined
  with `SensorManager.getRotationMatrix`.
- **The magnetometer always runs.** It is half of the fallback, reports how well the phone is calibrated, and
  reveals nearby magnets.
- **Without a magnetometer the answer is `SensorMissing`**, even if a rotation vector exists. Such a rotation
  vector is relative to wherever the phone happened to start and knows nothing about north. The answer is the same
  if the phone has neither a rotation vector nor an accelerometer, because its tilt is then unknown.

Sensors deliver 25 readings a second. The dial is animated between them, so a faster rate would only cost
battery.

### 2. Which way is "forward"?

`HeadingCalculator` receives a 3×3 rotation matrix and returns a heading. Each *column* of the matrix is one
axis of the phone, expressed as (east, north, up): column 0 is the right edge, column 1 the top edge, and
column 2 points out of the screen.

Android's own `getOrientation` always uses the top edge. That is right for a phone lying flat but useless for
one held upright, because its top edge points at the sky. So the calculator uses:

| The phone's top edge is raised | Heading comes from |
|---|---|
| up to 45° | the top edge |
| 45° to 70° | a smooth blend of the two |
| above 70° | the direction the back of the phone faces, where the user is looking |

It also takes the rotation of the screen into account, which matters on tablets. If no direction can be
derived, it returns `null` and that sample is dropped.

### 3. Smoothing on a circle

Headings are circular: 359° and 1° are neighbours, and their average is 0°, not 180°. **Everything that
compares two headings goes through `CompassMath.shortestDelta`**, which gives the signed turn the short way
round.

`CircularSmoother` is a low-pass filter built on it. Its strength adapts: small changes are noise or a
trembling hand and are damped heavily, while large changes mean that the person is turning, so the filter
opens up. It works with time constants instead of a fixed factor, so it behaves the same at any sensor rate.
After a gap of more than a second it starts afresh.

### 4. Two outputs

`CompassViewModel` turns the readings into two streams, because the dial and the text need different things:

| Stream | Changes | Used by |
|---|---|---|
| `headingDegrees` | with every reading | the moving dial |
| `uiState` | only when a word or the whole-degree number changes | all text |

Compose therefore redraws text only when it really changes. Two small filters keep the text calm:
`WholeDegreeStabilizer` stops the number flickering between two degrees, and `SettledDirectionDetector`
prevents vibration on every wobble when somebody stands exactly between two directions.

The direction's name is always derived from the number on screen, so the two can never disagree. Each of the
eight directions owns the 45° around it, lower edge included: north is 337.5° up to 22.5°.

### 5. Moving the dial

`rememberDialHeading` animates between readings with a spring that does not overshoot. It returns an
*unwrapped* angle: turning from 359° to 1° goes from 359 to 361, so the dial never spins the long way round.
Changes that are too small to see are ignored, so a phone at rest stops drawing altogether.

### 6. Switching off

`CompassViewModel` shares one sensor connection among all screens. When the last one stops, for example because
the user leaves the app, the sensors are switched off after `SENSOR_LINGER_MILLIS`. The delay only bridges the
hop from one screen to the next.

### Tuning values

All in one place, as they are written in the code. `DocumentationTest` compares this table with the source.

| Name | Value | File | Meaning |
|---|---|---|---|
| `SAMPLING_PERIOD_MICROS` | `40_000` | `AndroidCompassSource.kt` | Time between readings: 25 a second |
| `STARTING_NOTICE_MILLIS` | `400L` | `AndroidCompassSource.kt` | Wait before "Getting ready" replaces an earlier reading, so that it does not flash |
| `SILENCE_CHECK_MILLIS` | `1_000L` | `AndroidCompassSource.kt` | How often the watchdog looks |
| `SILENCE_LIMIT_MILLIS` | `3_000L` | `AndroidCompassSource.kt` | Silence after which a sensor counts as failed |
| `VECTOR_BLEND` | `0.25f` | `AndroidCompassSource.kt` | Low-pass filter of the fallback sensors |
| `SIN_45` | `0.7071f` | `HeadingCalculator.kt` | Tilt at which the blend begins, as a sine |
| `SIN_70` | `0.9397f` | `HeadingCalculator.kt` | Tilt at which the blend is complete, as a sine |
| `steadyTimeConstant` | `0.40f` | `CircularSmoother.kt` | Seconds; damping while the phone is held still |
| `turningTimeConstant` | `0.07f` | `CircularSmoother.kt` | Seconds; damping during a real turn |
| `turningThresholdDegrees` | `20f` | `CircularSmoother.kt` | Difference that counts fully as a turn |
| `MAX_GAP_SECONDS` | `1f` | `CircularSmoother.kt` | Longer gaps restart the filter |
| `thresholdDegrees` | `0.7f` | `HeadingStabilizers.kt` | How far the heading must move before the number changes |
| `marginDegrees` | `5f` | `HeadingStabilizers.kt` | How far inside a new direction before it vibrates |
| `EXPECTED_RANGE` | `20f..75f` | `SensorQuality.kt` | Field strength in µT; outside it a magnet is near |
| `CLEAR_RANGE` | `24f..68f` | `SensorQuality.kt` | Field strength in µT at which the warning goes away |
| `TIME_CONSTANT` | `0.5f` | `SensorQuality.kt` | Seconds; damping of the field strength |
| `SENSOR_LINGER_MILLIS` | `800L` | `CompassViewModel.kt` | Sensors stay on this long after the last screen stops |
| `MIN_VISIBLE_CHANGE_DEGREES` | `0.15f` | `DialHeading.kt` | Smaller changes do not move the dial |
| `stiffness` | `180f` | `DialHeading.kt` | Speed of the dial's spring |

## What the app says when it cannot be sure

`CompassSource` reports one of four things, and the interface has an honest answer to each:

| `CompassReading` | When | On screen |
|---|---|---|
| `Starting` | No reading has arrived yet | "…" instead of a direction, a dial without a needle, "Getting ready" |
| `SensorMissing` | The phone has no magnetometer, or no sensor for its tilt | No dial at all, a large explanation, no calibration button |
| `NotResponding` | The sensors have been silent for too long | "…", a dial without a needle, advice to reopen the app |
| `Heading` | A real reading | Direction, needle, number and the status below |

A watchdog in `AndroidCompassSource` notices sensors that exist but never deliver. It first switches from the
rotation vector to the fallback, and reports `NotResponding` only if that stays silent too. It then keeps
registering both in turn, so the direction returns by itself as soon as one of them delivers.

With a heading, the status card gives one verdict, `SensorStatus`:

| Status | Cause |
|---|---|
| `INTERFERENCE` | The magnetic field is far stronger or weaker than the Earth's |
| `NEEDS_CALIBRATION` | The magnetometer calls itself unreliable |
| `LOW` | The magnetometer reports low accuracy, or the estimated error is 45° or more |
| `FAIR` | Medium accuracy, or an estimated error of 25° or more |
| `GOOD` | Everything else |

- `CompassAccuracy.from` takes the worse of two signals: the magnetometer's status and the rotation vector's
  error estimate. The rotation vector's own status is not used, because many phones never update it. The error
  estimate alone can never cause `NEEDS_CALIBRATION`, because some phones always report a pessimistic one.
- `MagneticInterferenceDetector` uses the strength of the field: 25 to 65 µT is normal on Earth. The limits for
  raising and clearing the warning differ, so it does not blink.
- Interference is named before poor accuracy, because the magnet is the cause and the accuracy the symptom.

## Screens

`AppNavigation` connects five screens. A double tap cannot open a screen twice (`openOnce`) or close the
compass underneath (`popFromVisibleScreen`).

```
Compass ──► Calibration
   ├──────► How to use
   └──────► Settings ──► About
```

| Screen | File | Purpose |
|---|---|---|
| Compass | `CompassScreen.kt` | Direction, dial, status card, buttons |
| Calibration | `CalibrationScreen.kt` | Animation of the figure-of-8 movement with the live sensor status. Its button only closes the screen: Android calibrates by itself, and the app does not pretend otherwise |
| How to use | `HowToScreen.kt` | Six illustrated tips |
| Settings | `SettingsScreen.kt` | Language, theme, vibration, sound |
| About | `AboutScreen.kt` | Version, privacy, magnetic north, font credits |

All except the compass share the frame in `SubScreen.kt`: a labelled back button, a title, scrolling content
and an optional footer.

**The compass screen has three layouts**, chosen from the state and the window's shape:

- `TallLayout`, for portrait. It measures all text first and gives the dial the height that is left. If that would
  make the dial smaller than 260 dp, as on a 5-inch phone, the line "Your direction" is left out. The dial never
  gets smaller than 200 dp; with large system fonts the part above the buttons scrolls instead.
- `WideLayout`, for windows that are wider than high and at least 600 dp wide, such as tablets and foldables held
  sideways: dial on one side, words and buttons on the other.
- `SensorMissingLayout`, without a dial.

In `TallLayout` and `SensorMissingLayout` the buttons stay at the bottom of the screen (`ButtonsAtBottom`), whatever
the size of the phone or the text.

All three share `Header`, with the app's name and the settings button. If a long name, a narrow phone or a large
system font leaves too little room, the name shrinks to 16sp at the smallest. Where even that would be cut off, it
is left out, and the button and the dial keep their size.

The app stays in portrait, set in `AndroidManifest.xml`, so that the screen does not flip while the phone lies
flat. Android 16 and later ignore this on displays at least 600 dp wide at their narrowest, so tablets and unfolded
phones can be turned sideways there and get `WideLayout`. On older versions they show `TallLayout` in portrait.

`DirectionFeedback` vibrates and plays a sound when the settled direction changes, never for the first direction
after opening. North gets a firmer vibration than the others. Vibration goes through the view, so it needs no
permission and respects the phone's own setting. The sound is loaded only while it is switched on.

## The dial

`CompassDial.kt` draws the whole instrument with code; there are no images. The card turns, the pointer at the
top is fixed, and the gold half of the needle always points north.

It consists of layers, so that a moving frame does as little work as possible:

| Layer, from the back | While the phone turns |
|---|---|
| Face, rim and shadow | Unchanged |
| Lotus, ticks and needle | One cached layer is rotated |
| Names and numbers | Measured once, then only placed; they stay upright |
| Hub with the number of degrees | Redrawn when the number changes |
| Pointer | Unchanged |

- The heading arrives as a `State<Float>` and is **read only while drawing**. Reading it in a composable's body
  would recompose the screen on every frame.
- All sizes are fractions of the dial's radius, so it looks the same on every screen.
- Text on the dial ignores the system font size, because it would no longer fit. The large words above the dial
  follow it.
- The four names always have the same size. They are measured in every language and shrink together until the
  longest fits. North and south share the ring with the needle and get less room than east and west, which may
  reach further towards the hub (`LABEL_MAX_WIDTH`, `SIDE_LABEL_MAX_WIDTH`).

## Settings

`AppSettings` holds four values. `SettingsRepository` stores them with Jetpack DataStore in a file named
`settings` inside the app's private storage.

| Setting | Key | Default |
|---|---|---|
| Language | `language` | The app's own language |
| Theme: light, dark, same as phone | `theme` | Dark |
| Vibration on a new direction | `haptics` | On |
| Sound on a new direction | `sound` | Off |

Enums are stored by name, so **entries of `AppLanguage` and `ThemeMode` must never be renamed**. An unknown name
or an unreadable file leads to the defaults, never to a crash. A damaged file is replaced
(`SettingsRepository.replaceDamagedFile`), so that settings can be saved again.

`SettingsViewModel.settings` is `null` until the file has been read. That is what the splash screen waits for.

## Languages and editions

Every language is a separate app, called an *edition*, on its own Git branch. It offers its own language and
English. The full guide, including how to add a language, is
[docs/MULTILINGUAL_ARCHITECTURE.md](docs/MULTILINGUAL_ARCHITECTURE.md). In short:

- `Edition.kt`, `res/values/edition.xml`, and `applicationId` with `localeFilters` in `app/build.gradle.kts`
  define an edition.
- `AppLanguage.kt` lists the two languages. `LanguageAppearance.kt` gives each its name and fonts.
- English texts are in `res/values/`, because Android falls back to that folder. The app's own language is in
  `res/values-xx/`.
- `ProvideAppLanguage.kt` wraps all screens in a context with the chosen locale, so `stringResource()` follows the
  choice made inside the app. The phone's language is neither read nor changed. The screen reads from right to left
  if the chosen language does, whatever the phone uses. The dial is drawn, not laid out, so it is never mirrored.
- Numbers are written with `formatNumber()` or `pluralNumberResource()`, in the digits of the chosen language. A
  language whose tag names a script always gets 0 to 9, because some versions of Android would use those of another
  script.
- The second line under the direction shows the same word in the other language (`AppLanguage.companion`).

## Theme and text

- `Color.kt` holds the palette, forest green, ivory and antique gold, as Material 3 colour schemes for light and
  dark, plus `DialColors` for the instrument. The dial is deep green in both.
- `Theme.kt` applies colours and typography. Dark is the default.
- `Type.kt` defines the type scale. Nothing outside the dial is smaller than 16sp. Lines are taller than usual for
  Latin text, because Indian scripts stack signs above and below the letters.
- Fonts are bundled, because the built-in Indian fonts differ between phone makers. A sans is used for reading and
  a serif for large words, if the script has one.
- `Buttons.kt` has the one button shape, always an icon with a word. `ButtonGroup` places buttons side by side if
  every word fits and stacks them otherwise, so that no word is ever broken in the middle.
- `WholeWordsText.kt` is for headings, labels and messages. If one word alone is wider than its place, as happens
  in languages with long words when the system font is large, the text shrinks until the word fits, but never below
  16 dp. Paragraphs use the ordinary `Text` and keep the size the user has chosen.

## Accessibility

- The dial is a single TalkBack element that speaks a full sentence, such as "Compass. You are facing North, 0
  degrees."
- The direction and the status card are polite live regions: changes are read aloud without interrupting.
- Status is told by wording and icon shape. Colour only underlines it.
- The app's name, the title of each screen and the section titles in Settings are marked as headings. In Settings, a
  whole row is one touch target with the role of a radio button or a switch.
- Buttons are at least 52dp tall, the main ones 64dp.
- All text except that on the dial follows the system font size. Screens scroll when it no longer fits.

## Build

| File | Role |
|---|---|
| `settings.gradle.kts` | Repositories and the single module `:app` |
| `build.gradle.kts` | Plugin versions. Android Gradle Plugin 9 compiles Kotlin itself; the Kotlin plugin is listed only to choose its version |
| `app/build.gradle.kts` | Everything about the app: SDK levels, id, languages, signing, dependencies |
| `gradle/libs.versions.toml` | Every library and plugin version |
| `gradle.properties` | Parallel builds, build cache and configuration cache are on |

- **Debug** builds are larger and slower. **Release** builds are shrunk and optimised by R8 without any extra
  rules.
- **Signing:** release builds use the key in `keystore.properties` if that file exists, and the debug key
  otherwise. See [README.md](README.md#sign-with-your-own-key).
- `localeFilters` drops library texts in other languages. Language splitting is off for app bundles, because the
  language is chosen inside the app and both must be installed.
- The tests read resources, sources and documents directly, so these are declared as test inputs in
  `app/build.gradle.kts`. Without that, Gradle would skip the tests after a change to a text only.

## Privacy

The app requests no permissions and has no internet access. Nothing is collected, and no library for ads or
analytics is included. Settings stay in the app's private storage. Backup and device transfer are switched off
(`allowBackup`, `data_extraction_rules.xml`), so they do not leave the phone.

The merged manifest contains one permission, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. AndroidX adds it for the
app's internal use; it grants nothing and is never shown to the user.

## Tests

Unit tests in `app/src/test` run on the computer in seconds:

| File | Checks |
|---|---|
| `CompassMathTest.kt` | Wrapping, whole degrees, the short way round |
| `CompassDirectionTest.kt` | Limits of the eight directions, north across the seam |
| `HeadingCalculatorTest.kt` | Flat, tilted, rolled and upright phones; rotated screens; unusable matrices |
| `CircularSmootherTest.kt` | The 359°/0° seam, noise, speed, independence of the sensor rate |
| `HeadingStabilizersTest.kt` | A calm number and calm vibration |
| `SensorQualityTest.kt` | Accuracy levels and magnet detection |
| `CompassViewModelTest.kt` | Number and name agree, no false headings, sensors shared and switched off |
| `SettingsRepositoryTest.kt` | The first launch uses the app's own language and the dark theme, choices survive a restart, unknown values and a damaged file are harmless |
| `TranslationsTest.kt` | Every text in both languages, placeholders intact, one script in each file, eight different direction names, the same app name on the launcher and inside, no Indian text in Kotlin, no third language |
| `FontCoverageTest.kt` | Every bundled font has every letter and digit that the app shows |
| `TeluguTextTest`, or its counterpart for the app's language | The agreed wording in the app's own language |
| `DocumentationTest.kt` | The documents name files, links, versions and tuning values that exist; no two apps have the same name, and none is longer than Google Play allows |

`StringFiles.kt` helps the tests in `localization/` read the string files.

Instrumented tests in `app/src/androidTest` need a phone or an emulator:

| File | Checks |
|---|---|
| `CompassFlowTest.kt` | The whole interface with scripted readings, once in each language: all directions, every sensor state, calibration, language switching, a double tap on Back, button size, reading direction, digits of the right script, everything visible on a 5-inch phone, the buttons at the bottom visible at every text size, the app's name on a narrow phone and in large text, whole words in headings and messages at 200 % |
| `AndroidCompassSourceTest.kt` | On real or emulated sensors: the fallback agrees with the rotation vector within 5° |
| `MainActivityTest.kt` | The icon returns to the app that was opened from the installer, without a second copy |

`CompassFlowTest` replaces `CompassSource` with a scripted one, so it can also show states that an emulator
cannot produce, such as a missing sensor.

Not covered by any test: how accurate a particular phone is, how texts look, and whether they sound natural.
Those need a person.

## Decisions and their reasons

| Decision | Reason |
|---|---|
| Magnetic north, not true north | True north needs the phone's location, and with it a permission. The difference is small in India, and the About screen explains it |
| The app's own language on first launch, whatever the phone uses | Many people keep their phone in English although they read their own language more easily |
| The dark theme on first launch, whatever the phone uses | The owner of the project chose it for every edition. The settings offer light and "same as phone" |
| No `localeConfig` | Android would offer a second language setting that could contradict the one in the app |
| One app per language instead of one app with many | The app must stay simple: its own name, its own language, English, nothing to search through |
| Branches instead of Gradle flavours | Each app contains only its own fonts and texts and can be developed separately. The price is merging shared work |
| The Git repository uses SHA-256, not SHA-1 | The owner of the project chose it when the repository was created on GitHub, and it cannot be changed there. Commit IDs have 64 characters, and Git can neither push to nor fetch from a SHA-1 copy of the project |
| One Kotlin package for all editions | Renaming it would cause a conflict in every later merge |
| No dependency injection framework | There are two objects to provide |
| Heading and text are separate streams | Text changes rarely, the dial every frame |
| No needle without a reading | A compass that points somewhere looks as if it knew |
| The app's name is left out when there is no room for it | Stacking it above the settings button would take height from the dial, and half a name looks broken |
| The buttons of the compass screen do not scroll | On a small phone or with large text they were below the edge of the screen, and nothing showed that they were there |
| The activity is `singleTop` | After "Open" in the installer, Android 8 put a second compass on top of the first when the icon was tapped, and Back led to the same screen again |
| The calibration button only says "OK" | The app cannot calibrate the sensor, only show the movement that helps the phone do so |
| Compose BOM 2026.09.00 | Later versions need compile SDK 37.1. Lint reports the available update; that is expected |
| Espresso is named explicitly | The version that Compose brings along crashes on current Android |

## Known limits

- The accuracy depends on the phone's sensor. It has been checked on an emulator only, whose sensors are
  simulated.
- Iron, magnets, vehicles and magnetic phone covers disturb every compass. The app can warn only about strong
  disturbances.
- Phones without a magnetometer cannot show a direction. The app can still be installed and says so.
- The direction shown is magnetic north.

## How to make common changes

**Add or change a text.** Edit `res/values/strings.xml` and the `strings.xml` of the app's own language, and use
`stringResource()`. `TranslationsTest` fails if one is missing.

**Add a setting.** Add it to `AppSettings`, add a key and a setter in `SettingsRepository`, a function in
`SettingsViewModel`, a row in `SettingsScreen`, the callback in `AppNavigation`, and the texts. Extend
`SettingsRepositoryTest`.

**Add a screen.** Build it on `SubScreen`, add a route in `AppNavigation`, and open it with `openOnce`. Extend
`CompassFlowTest`.

**Add a sensor state.** Extend `CompassReading` or `SensorStatus`. The compiler then points to every `when` that
needs an answer. Add title, detail and icon in `StatusCard.kt`, and the state to the tests.

**Change how the needle feels.** Adjust the [tuning values](#tuning-values), then run `CircularSmootherTest` and
`HeadingStabilizersTest`, which describe the behaviour to keep. Try it on a real phone.

**Update a library.** Change `gradle/libs.versions.toml` and run all tests, including the ones on a phone.

**Add a language.** Follow [the guide](docs/MULTILINGUAL_ARCHITECTURE.md#add-a-language-app-step-by-step).

After every change, bring the documents up to date. [AGENTS.md](AGENTS.md#keep-the-documentation-true) lists which
part belongs to which kind of change.

## File index

Paths are relative to `app/src/main/java/com/diksoochi/compass/`.

| File | Role |
|---|---|
| `DiksoochiApp.kt` | Application object; owns the compass source and the settings |
| `MainActivity.kt` | The only activity: splash screen, language, theme, navigation |
| **`core/`** | |
| `CompassMath.kt` | Wrapping angles, whole degrees, the short way round |
| `CompassDirection.kt` | The eight directions and their sectors |
| `HeadingCalculator.kt` | Rotation matrix to heading, for any tilt and screen rotation |
| `CircularSmoother.kt` | Adaptive low-pass filter for headings |
| `HeadingStabilizers.kt` | Calm number (`WholeDegreeStabilizer`) and calm vibration (`SettledDirectionDetector`) |
| `SensorQuality.kt` | `CompassAccuracy` and `MagneticInterferenceDetector` |
| **`sensor/`** | |
| `CompassSource.kt` | The interface to the sensors, and `CompassReading` |
| `AndroidCompassSource.kt` | The real sensors: choice, fallback, watchdog |
| **`data/`** | |
| `AppLanguage.kt` | The languages of the app |
| `Edition.kt` | The language this edition is made for |
| `AppSettings.kt` | The user's choices, with defaults, and `ThemeMode` |
| `SettingsRepository.kt` | Stores and reads them |
| **`ui/`** | |
| `AppNavigation.kt` | Routes, transitions, protection against double taps |
| **`ui/compass/`** | |
| `CompassViewModel.kt` | Readings to `uiState` and `headingDegrees` |
| `CompassUiState.kt` | What the screen shows, and `SensorStatus` |
| `CompassScreen.kt` | Main screen and its three layouts |
| `CompassDial.kt` | Drawing of the instrument |
| `DialHeading.kt` | Smooth movement of the dial between readings |
| `DirectionFeedback.kt` | Vibration and sound |
| `DirectionText.kt` | Name of each direction |
| **`ui/calibration/`, `ui/howto/`, `ui/about/`** | |
| `CalibrationScreen.kt` | Figure-of-8 movement and live status |
| `HowToScreen.kt` | Six tips |
| `AboutScreen.kt` | Version, privacy, credits |
| **`ui/settings/`** | |
| `SettingsScreen.kt` | The choices |
| `SettingsViewModel.kt` | Connects them to the repository |
| **`ui/components/`** | |
| `Buttons.kt` | `IconTextButton`, `ButtonGroup`, press animation |
| `StatusCard.kt` | Words, icon and colour for every sensor state |
| `SubScreen.kt` | Frame of all secondary screens |
| `WholeWordsText.kt` | Headings and messages that shrink rather than break a word |
| `Illustrations.kt` | Drawings for the tips, and the calibration animation |
| **`ui/language/`** | |
| `ProvideAppLanguage.kt` | Shows everything in the chosen language; second-language texts; the digits of numbers |
| `LanguageAppearance.kt` | Name and fonts of each language |
| **`ui/theme/`** | |
| `Color.kt` | Palette, colour schemes, dial colours |
| `Theme.kt` | Applies colours and typography |
| `Type.kt` | Fonts and the type scale |

Resources are in `app/src/main/res/`:

| Path | Contents |
|---|---|
| `values/strings.xml` | English, and the list of every text |
| `values-xx/strings.xml` | The app's own language |
| `values/edition.xml` | Name under the launcher icon, English subtitle |
| `values/languages.xml` | Names of the languages, credited fonts |
| `values/themes.xml`, `values/colors.xml` | Splash screen and window background |
| `font/`, with the licence in `app/src/main/assets/licenses/` | Bundled Noto fonts |
| `drawable/`, `mipmap-anydpi/` | Icons and the launcher icon, all vectors |
| `raw/direction_change.wav` | The optional sound |
| `xml/data_extraction_rules.xml` | Switches backup and transfer off |
