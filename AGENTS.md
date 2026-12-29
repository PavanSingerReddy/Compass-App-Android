# Instructions for AI assistants

These instructions are for every AI assistant that works on this project, whichever model or tool it is.
Human contributors follow the same rules.

This is an offline Android compass for older people, written in Kotlin and Jetpack Compose. Every
language is its own app on its own branch. Before you change anything, read:

1. [README.md](README.md): what the app is, how to build, test and install it.
2. [ARCHITECTURE.md](ARCHITECTURE.md): how the code works and why it is built this way.
3. [docs/MULTILINGUAL_ARCHITECTURE.md](docs/MULTILINGUAL_ARCHITECTURE.md): only for work on languages or
   branches.

## Keep the documentation true

**A change is not finished until README.md and ARCHITECTURE.md describe the project as it is after the
change.** Do this by yourself, in the same commit as the code, without being asked.

After every change to code, resources, build files, tests or branches:

1. Go through your diff and find what it affects:

   | You changed | Update |
   |---|---|
   | A Kotlin file: added, renamed, moved or deleted | `ARCHITECTURE.md`: "File index", and the section about that part |
   | Behaviour, data flow, states, sensor handling | `ARCHITECTURE.md`: the section that explains it |
   | A tuning constant | `ARCHITECTURE.md`: "Tuning values" |
   | A dependency, SDK level, Gradle, or build setting | `README.md`: "Requirements"; `ARCHITECTURE.md`: "Build" |
   | A feature, screen or setting the user can see | `README.md`: "What the app does"; `ARCHITECTURE.md`: "Screens" |
   | The look of a screen | `README.md`: the picture `docs/images/screens.png` |
   | A command, build output or signing | `README.md`: "Build and install" |
   | A test: added or removed | `ARCHITECTURE.md`: "Tests" |
   | A permission or anything that stores or sends data | `README.md` and `ARCHITECTURE.md`: "Privacy" |
   | Languages, editions, branches | `docs/MULTILINGUAL_ARCHITECTURE.md`; `README.md`: "This edition" |
   | A decision that would surprise the next reader | `ARCHITECTURE.md`: "Decisions and their reasons" |
   | How assistants should work here | This file |

2. Correct every statement that is now wrong, and remove what no longer applies. Search for the old name
   or value in all Markdown files.
3. Describe the present state. No change log, no "now", "new" or "previously": Git has the history.
4. Write only what you have checked in the code. Never claim that a test, build or device was tried when
   it was not.
5. Run `./gradlew testDebugUnitTest`. `DocumentationTest` fails when a file is missing from the file
   index, a link is dead, a version or tuning value is out of date, or two apps have the same name. It
   cannot tell whether an explanation is still correct. That is your part.

If a change affects none of this, leave the documents alone and say so in your summary.

Write the documents in plain English for a developer who has never seen the project.

## Commands

```sh
./gradlew testDebugUnitTest lintDebug   # after every change; no phone needed
./gradlew assembleDebug assembleRelease
./gradlew connectedDebugAndroidTest     # after changes to screens, sensors or navigation;
                                        # needs a phone or emulator that is lying still
```

Lint reports one known warning: a newer Compose BOM exists. It is held back on purpose, see
[Decisions and their reasons](ARCHITECTURE.md#decisions-and-their-reasons).

## Rules for the code

- **Never show a direction that was not measured.** No sample, default or remembered heading. Without a
  reading there is no needle, and the screen says why.
- **No permissions, internet, ads, analytics, accounts or data collection.**
- **No visible text in Kotlin.** Texts live in `strings.xml`, in English and in the app's own language. Both
  are needed for every new text.
- An app offers its own language and English, never a third.
- `core/` and `sensor/` know nothing about languages or the user interface.
- Compare headings only with `CompassMath.shortestDelta`. 359° and 1° are 2° apart.
- Read the moving heading only while drawing, never in a composable's body: it changes every frame.
- Never rename an entry of `AppLanguage` or `ThemeMode`, or a key in `SettingsRepository`. They are stored on
  people's phones.
- Never change a published `applicationId`. The Kotlin package stays `com.diksoochi.compass` in every
  edition.
- The users are older people. No text outside the dial is smaller than 16sp, buttons carry an icon and a word, and
  every message says in plain words what to do next.
- Add or change a test together with the behaviour it covers.

## Rules for Git

- `feature/telugu` is the default branch. There is no `main`; do not create one.
- Work that concerns every language goes to `feature/telugu` first and is then merged into the other
  language branches. Never merge another language branch into `feature/telugu`.
- Keep shared changes and changes to one language in separate commits.
- Never push, force-push, reset, clean, delete a branch or rewrite history unless the user asks for exactly
  that.
- Never commit keystores, `keystore.properties`, `local.properties` or built packages.
