# Multilingual architecture

One compass, several language editions. Each edition is the same app with its own name, first
language and Git branch. This guide explains how the languages work and how to add another one.

- [Editions and branches](#editions-and-branches)
- [How a language is put together](#how-a-language-is-put-together)
- [Add a language, step by step](#add-a-language-step-by-step)
- [Test a language](#test-a-language)
- [Share improvements between branches](#share-improvements-between-branches)
- [Rules that keep every edition working](#rules-that-keep-every-edition-working)

## Editions and branches

| Branch | App | First language | Status |
|---|---|---|---|
| `main` | దిక్సూచి | Telugu | Exists |
| `feature/hindi` | दिशासूचक | Hindi | Exists |
| `feature/tamil`, `feature/kannada`, `feature/malayalam`, `feature/marathi` | – | – | Create when work starts |

An **edition** is what differs between branches, and it is small on purpose:

| File | What the edition decides |
|---|---|
| `app/src/main/java/com/diksoochi/compass/data/Edition.kt` | Language on first launch |
| `app/src/main/res/values/edition.xml` | Name under the launcher icon, English subtitle |
| `app/build.gradle.kts` | `applicationId`, so that editions can be installed side by side |
| `README.md` | Title and introduction |

Everything else is shared: sensors, heading maths, view models, navigation, screens, themes and
accessibility. The Kotlin package stays `com.diksoochi.compass` in every edition. Renaming it would
make every later merge conflict.

## How a language is put together

| Part | Where |
|---|---|
| Translated texts | `res/values-te/strings.xml`, `res/values-hi/strings.xml`, … |
| English texts, and the list of every text there is | `res/values/strings.xml` |
| Each language's name for itself, credited typefaces | `res/values/languages.xml` |
| List of languages | `data/AppLanguage.kt` |
| Name and fonts of each language | `ui/language/LanguageAppearance.kt` |
| Font files, one set per script | `res/font/`, licences in `assets/licenses/` |
| Font families and the type scale | `ui/theme/Type.kt` |

English is in the default folder because Android falls back to it. A text that is missing in one
language can then never appear in another Indian language.

### Switching language

1. Settings lists `Edition.languages` and saves the choice with `SettingsRepository`. It is stored on
   the phone only, by the name of the `AppLanguage` entry.
2. `MainActivity` reads the choice before the first frame, so the wrong language never flashes.
3. `ProvideAppLanguage` wraps all screens in a context with the chosen locale. Every
   `stringResource()` below it follows, and the screen updates at once without restarting.

The phone's own language is neither read nor changed. The app deliberately does not declare a
`localeConfig` either: Android 13 and later would then offer a second language setting that could
contradict the one in the app.

The small line under the direction shows the same `direction_*` text in `AppLanguage.companion`,
which is English, or the edition's own language when the app is in English.

### Fonts

`ScriptFonts` holds the fonts of one script, a `lineHeightScale`, because some scripts need taller
lines, and a `displayLineStyle`, because some fonts reserve too much empty space below large words. Languages that share a script share the fonts: Marathi can use `DevanagariFonts` from the Hindi
branch as it is. The language is also passed to the text renderer, so that Marathi gets Marathi letter
shapes.

### Numbers

Use `AppLanguage.formatNumber()` or a `%d` placeholder, never `toString()`. Both write the digits that
are usual for the language: 45 in Telugu and Hindi, ४५ in Marathi.

## Add a language, step by step

Tamil is the example.

### 1. Create the branch

```sh
git switch main
git switch -c feature/tamil
```

This needs the shared language architecture on `main`. It was developed on `feature/hindi`, so if `main`
does not have `data/AppLanguage.kt` yet, bring the shared commits over once. The Telugu app looks and
works the same afterwards.

```sh
git switch main
git merge --ff-only 18464ab
git cherry-pick 5f158b7
```

Start from `main`, so that the branch contains only shared code and its own language. If the language
uses Devanagari, take the fonts from the Hindi branch:

```sh
git switch -c feature/marathi main
git checkout feature/hindi -- 'app/src/main/res/font/noto_*_devanagari_*.ttf' \
    app/src/main/assets/licenses/noto_devanagari_ofl.txt
```

### 2. Translate the texts

```sh
mkdir app/src/main/res/values-ta
cp app/src/main/res/values/strings.xml app/src/main/res/values-ta/strings.xml
```

Translate every text in the copy. Also:

- Remove `tools:locale` and the comment at the top, and give `app_name` and `app_subtitle` real values.
- Keep every `name`, and keep placeholders such as `%1$s` and `%2$d`.
- Write what an older person would say, not a word-for-word translation. Have a native speaker read
  all screens.
- `compass_description` is read aloud by TalkBack, so it must be a natural spoken sentence.

### 3. Add the fonts

Use static `.ttf` files from [Noto](https://fonts.google.com/noto) that also contain Latin letters and
the ° sign: a sans in Regular, SemiBold and Bold, and a serif in Bold. Name them
`noto_sans_tamil_regular.ttf` and so on. Add the licence to `assets/licenses/` and the font names to
`bundled_typefaces` in `languages.xml`.

In `Type.kt`:

```kotlin
val TamilFonts = ScriptFonts(
    text = FontFamily(
        Font(R.font.noto_sans_tamil_regular, FontWeight.Normal),
        Font(R.font.noto_sans_tamil_semibold, FontWeight.SemiBold),
        Font(R.font.noto_sans_tamil_bold, FontWeight.Bold),
    ),
    display = FontFamily(Font(R.font.noto_serif_tamil_bold, FontWeight.Bold)),
)
```

### 4. Register the language

| File | Add |
|---|---|
| `AppLanguage.kt` | `TAMIL("ta-IN"),` |
| `languages.xml` | `<string name="language_tamil" translatable="false">தமிழ்</string>` |
| `LanguageAppearance.kt` | A line for `AppLanguage.TAMIL` in `nameRes` and in `fonts`. The app does not compile until both are there. |
| `app/build.gradle.kts` | `"ta"` in `localeFilters` |

Settings shows the new language without further changes.

### 5. Make it an edition

| File | Change |
|---|---|
| `Edition.kt` | `defaultLanguage = AppLanguage.TAMIL` |
| `edition.xml` | The Tamil app name and `Tamil Compass` |
| `app/build.gradle.kts` | `applicationId = "com.diksoochi.compass.tamil"` |
| `README.md` | Title and introduction |

Do not change the `applicationId` after an edition has been published: phones would treat it as a
different app.

## Test a language

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew connectedDebugAndroidTest   # phone or emulator, lying still
```

These tests cover a new language as soon as it is in `AppLanguage`:

| Test | Checks |
|---|---|
| `TranslationsTest` | No missing, extra, empty or untranslated text; placeholders intact; no other script mixed in; no text written in Kotlin |
| `SettingsRepositoryTest` | The choice survives a restart |
| `CompassFlowTest` | All directions, sensor states, calibration and language switching, once in each language |

Add a `TamilTextTest` with the agreed wording, like `TeluguTextTest`.

Then look at every screen in light and dark, at font size 100 % and 200 %, on a small phone (360 dp
wide) and a tablet:

- Vowel signs and conjuncts are joined correctly, and nothing is cut off above or below. If lines
  collide, raise `lineHeightScale`. If the large direction name or the titles sit too high
  with a gap below, set `displayLineStyle` to `CompactLines`.
- The longest direction name fits on one line, and the four names on the dial clear the needle.
- No letter falls back to another font.

Finally, let TalkBack read the main screen, and try the compass on a real phone. An emulator cannot
show how accurate the sensors are.

## Share improvements between branches

Shared work goes to `main` first and flows from there into every language branch:

```sh
git switch main
# fix, test, commit
git switch feature/hindi
git merge main
./gradlew testDebugUnitTest lintDebug
```

- New text needs English and Telugu on `main`. After the merge, `TranslationsTest` and lint fail on each
  branch until its own translation is added. That is the reminder.
- If a merge conflicts in an edition file, keep the branch's own values.
- If shared work was done on a language branch, bring only those commits to `main`, never the edition:
  `git switch main && git cherry-pick <commit>`. Keep shared and edition changes in separate commits so
  that this is possible.
- Do not merge a language branch into `main`: it would turn the Telugu app into another edition.

## Rules that keep every edition working

1. No text in Kotlin. Use `stringResource()`, or `companionStringResource()` for the second line.
2. `core/` and `sensor/` know nothing about languages. They deal in degrees and `CompassDirection`, and
   only the screens turn those into words.
3. Never test which language is active inside a screen. Put the difference into strings,
   `LanguageAppearance.kt` or `ScriptFonts`.
4. Never rename an `AppLanguage` entry, because its name is what is stored on people's phones.
5. Change a language's agreed wording only on purpose: `TeluguTextTest` and its siblings protect it.
6. Leave room for text to grow. Use `ButtonGroup`, wrapping rows and auto-sized lines instead of fixed
   widths.
