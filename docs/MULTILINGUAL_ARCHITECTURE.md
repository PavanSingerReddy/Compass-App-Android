# Multilingual architecture

One compass, one app for each language. Every app offers exactly two languages, its own and English, and
has its own name and Git branch. This guide explains how that works and how to add another language. For
everything that is not about languages, see [ARCHITECTURE.md](../ARCHITECTURE.md).

- [Editions and branches](#editions-and-branches)
- [How a language is put together](#how-a-language-is-put-together)
- [Add a language app, step by step](#add-a-language-app-step-by-step)
- [Test a language](#test-a-language)
- [Share improvements between branches](#share-improvements-between-branches)
- [Rules that keep every edition working](#rules-that-keep-every-edition-working)

## Editions and branches

| Branch | App | Languages in the app | Texts | Script |
|---|---|---|---|---|
| `feature/telugu` (default branch) | దిక్సూచి | Telugu, English | `values-te` | Telugu |
| `feature/hindi` | दिशासूचक | Hindi, English | `values-hi` | Devanagari |
| `feature/tamil` | திசைகாட்டி | Tamil, English | `values-ta` | Tamil |
| `feature/bengali` | কম্পাস | Bengali, English | `values-bn` | Bengali |
| `feature/marathi` | होकायंत्र | Marathi, English | `values-mr` | Devanagari |
| `feature/gujarati` | હોકાયંત્ર | Gujarati, English | `values-gu` | Gujarati |
| `feature/kannada` | ದಿಕ್ಸೂಚಿ | Kannada, English | `values-kn` | Kannada |
| `feature/odia` | କମ୍ପାସ | Odia, English | `values-or` | Oriya |
| `feature/malayalam` | വടക്കുനോക്കി | Malayalam, English | `values-ml` | Malayalam |
| `feature/punjabi` | ਦਿਸ਼ਾ ਸੂਚਕ | Punjabi, English | `values-pa` | Gurmukhi |
| `feature/assamese` | কম্পাছ | Assamese, English | `values-as` | Bengali |
| `feature/nepali` | नेपाली कम्पास | Nepali, English | `values-ne` | Devanagari |
| `feature/maithili` | मैथिली कम्पास | Maithili, English | `values-mai` | Devanagari |
| `feature/santali` | ᱠᱚᱢᱯᱟᱥ | Santali, English | `values-sat` | Ol Chiki |
| `feature/sindhi` | क़ुतुबनुमा | Sindhi, English | `values-b+sd+Deva` | Devanagari |

No two apps have the same name, because people would confuse them on their phone and in a shop such as Google
Play. Nepali and Maithili both say कम्पास, so these two put the name of the language first.

There is no `main` branch. `feature/telugu` takes its place: new languages start from it, and shared
improvements go there first.

An **edition** is what makes a branch its own app, and it is small on purpose:

| File | What it decides |
|---|---|
| `app/src/main/java/com/diksoochi/compass/data/Edition.kt` | Language on first launch |
| `app/src/main/res/values/edition.xml` | Name under the launcher icon, English subtitle |
| `app/build.gradle.kts` | `applicationId`, so that the apps can be installed side by side, and `localeFilters` |
| `README.md` | Title, introduction and the table "This edition" |
| `docs/images/screens.png` | Pictures of the app for the README |

Besides these, a branch differs only in its own language: texts, fonts, their registration and the test of the
agreed wording.

Everything else is shared: sensors, heading maths, view models, navigation, screens, themes, accessibility,
`ARCHITECTURE.md`, `AGENTS.md` and this guide. The Kotlin package stays `com.diksoochi.compass` in every edition.
Renaming it would make every later merge conflict.

## How a language is put together

| Part | Where |
|---|---|
| Texts in the app's own language | `res/values-te/strings.xml`, in the Hindi app `res/values-hi/strings.xml`, … |
| English texts, and the list of every text there is | `res/values/strings.xml` |
| Each language's name for itself, credited typefaces | `res/values/languages.xml` |
| The app's two languages | `data/AppLanguage.kt` |
| Name and fonts of each language | `ui/language/LanguageAppearance.kt` |
| Font files for the app's script | `res/font/`, licence in `assets/licenses/` |
| Font families and the type scale | `ui/theme/Type.kt` |

English is in the default folder because Android falls back to it when a translation is missing.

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

`ScriptFonts` holds the fonts of one script and two optional settings. `lineHeightScale` is for a script that needs
taller lines than the others; none of the apps sets it. `displayLineStyle` is for a font that reserves too much empty
space below large words, as Noto Serif Devanagari does.

Languages that share a script share the fonts: Hindi, Marathi, Nepali, Maithili and Sindhi use the same files, and so
do Bengali and Assamese. The language is also passed to the text renderer, so that Marathi gets Marathi letter shapes.

### Numbers

Use `AppLanguage.formatNumber()`, or `pluralNumberResource()` for a text with a `%d` placeholder, never `toString()`.
Both write the digits that are usual for the language. Bengali, Assamese, Marathi, Nepali and Santali have their own
digits, such as ४५ in Marathi; the other apps show 45. Android decides which ones, and an old version that does not
know a language writes 45. A language whose tag names a script always gets the digits 0 to 9, see
[A language with several scripts](#a-language-with-several-scripts).

The figure of 8 in the calibration texts is a shape, not a number. Always write the Latin 8, because ८ and ৮ look
different. If the language has its own digits, say "the English 8". Attach a case ending directly to it, as in the
Nepali 8को, or a line may break between the two.

### Reading direction

A language written from right to left needs no extra code. `ProvideAppLanguage` sets the direction from the
language, rows and back arrows follow, and the dial stays as it is. In new screens use `start` and `end`, never
`left` and `right`, `placeRelative` instead of `place`, and `android:autoMirrored="true"` for icons that point
along the text. None of the apps is written from right to left today, so nothing tests this. Try it before you add one.

## Add a language app, step by step

Tamil is the example, because the Tamil app was made this way. `git diff feature/telugu feature/tamil` shows the
result. For another language, use its name and its code instead of `tamil` and `ta`.

The new branch starts as the Telugu app, and the new language then takes the place of Telugu.

### 1. Create the branch

```sh
git switch feature/telugu
git switch -c feature/tamil
```

### 2. Replace the texts

```sh
git rm -r app/src/main/res/values-te
mkdir app/src/main/res/values-ta
cp app/src/main/res/values/strings.xml app/src/main/res/values-ta/strings.xml
```

Translate every text in the copy. Also:

- Remove `tools:locale` and the comment at the top, and give `app_name` and `app_subtitle` real values.
- Keep every `name`, and keep placeholders such as `%1$s` and `%2$d`.
- Write what an older person would say, not a word-for-word translation. Have a native speaker read
  all screens.
- Look up the four directions in a dictionary, even if they seem obvious. In Santali, two common words for
  north and south also mean left and right, and sources disagree about which is which.
- Keep the words on the main screen short. `calibration` and `how_to_use` stand side by side only if both fit, and
  otherwise take height from the dial. The Tamil app says "Help" for `how_to_use`, because the literal
  translation is too long.
- `compass_description` is read aloud by TalkBack, so it must be a natural spoken sentence.

### 3. Replace the fonts

```sh
git rm app/src/main/res/font/noto_*_telugu_*.ttf app/src/main/assets/licenses/noto_telugu_ofl.txt
```

Use static `.ttf` files from [Noto](https://fonts.google.com/noto) that also contain Latin letters and
the ° sign: a sans in Regular, SemiBold and Bold, and a serif in Bold. Name them
`noto_sans_tamil_regular.ttf` and so on, and add their licence to `assets/licenses/`.

Check three things, because the Noto families differ:

- The Latin letters really get bolder in SemiBold and Bold. If they do not, as in Noto Sans Kannada, copy them from
  Noto Sans and Noto Serif.
- Letters sit in the middle of their line, so that a word on a button is level with its icon. If they do not, set
  the ascent and descent in the font file, as was done for Kannada and Odia.
- There is a serif. Ol Chiki has none, so the Santali app uses the bold sans for large words.

A language in Devanagari, such as Marathi, can take the files from the Hindi branch instead:

```sh
git checkout feature/hindi -- 'app/src/main/res/font/noto_*_devanagari_*.ttf' \
    app/src/main/assets/licenses/noto_devanagari_ofl.txt
```

In `Type.kt`, replace `TeluguFonts`. For Devanagari, copy `DevanagariFonts` from the Hindi branch.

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

### 4. Register the language and name the app

| File | Change |
|---|---|
| `AppLanguage.kt` | `TELUGU("te-IN")` becomes `TAMIL("ta-IN")`. For a language with several scripts, see [below](#a-language-with-several-scripts) |
| `LanguageAppearance.kt` | The Telugu line in `nameRes` and in `fonts` becomes Tamil |
| `languages.xml` | `language_telugu` becomes `<string name="language_tamil" translatable="false">தமிழ்</string>`; name the new fonts in `bundled_typefaces` |
| `Edition.kt` | `defaultLanguage = AppLanguage.TAMIL` |
| `edition.xml` | The Tamil app name and `Tamil Compass`. The name must differ from every other in [the table](#editions-and-branches) and have at most 30 characters, the limit of Google Play |
| `app/build.gradle.kts` | `applicationId = "com.diksoochi.compass.tamil"`, and `"ta"` instead of `"te"` in `localeFilters` |
| `TeluguTextTest.kt` | Becomes `TamilTextTest.kt` with the agreed Tamil wording |
| `README.md` | Title, introduction and the table "This edition" |
| `docs/images/screens.png` | New pictures, once the app runs |
| This guide | The branch's row in [Editions and branches](#editions-and-branches) |

The app does not compile until `AppLanguage`, `LanguageAppearance` and `Edition` agree, so nothing can be
forgotten there. Settings shows the new language without further changes.

Do not change the `applicationId` after an app has been published: phones would treat it as a different
app.

### A language with several scripts

Android assumes one script for each language, and for Sindhi that is Arabic. The Sindhi app is written in Devanagari,
as is usual in India, so it names the script in three places. Without it, Android shows the English texts instead.

| Place | Sindhi |
|---|---|
| Tag in `AppLanguage.kt` | `sd-Deva-IN` |
| Folder of the texts | `values-b+sd+Deva` |
| `localeFilters` in `app/build.gradle.kts` | `"b+sd+Deva"` |

Some versions of Android, such as 11, do not know Sindhi in Devanagari and would write its numbers in the Arabic digits
٠ to ٩. `ProvideAppLanguage.kt` therefore asks for the digits 0 to 9 whenever a tag names a script. Do not add that wish
to the tag itself (`-u-nu-latn`): Android 8 then shows the English texts. Run `CompassFlowTest` on Android 8, on 11 and
on the newest version, because only a phone shows such differences.

## Test a language

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew connectedDebugAndroidTest   # phone or emulator, lying still
```

These tests need no changes for a new language:

| Test | Checks |
|---|---|
| `TranslationsTest` | The app offers its own language and English only; no missing, extra, empty or untranslated text; placeholders intact; no other script mixed in; eight different direction names; the same app name on the launcher and inside; no Indian text written in Kotlin |
| `FontCoverageTest` | The bundled fonts have every letter and digit that is shown |
| `SettingsRepositoryTest` | The first launch uses the app's own language; the choice survives a restart |
| `DocumentationTest` | The documents name files, links, versions and values that exist; every app has a name of its own |
| `CompassFlowTest` | All directions, sensor states, calibration and language switching, once in each language |

Then look at every screen in light and dark, at font size 100 % and 200 %, on a small phone (360 dp
wide) and a tablet with Android 16 or later, turned sideways. Use a real tablet or a tablet emulator: a phone emulator
with a larger screen size set by `wm size` stays in portrait and never shows the wide layout.

- Vowel signs and conjuncts are joined correctly, and nothing is cut off above or below. If lines
  collide, raise `lineHeightScale`. If the large direction name or the titles sit too high with a gap
  below, set `displayLineStyle` to `CompactLines`.
- The app's name is shown in full beside the settings button at 100 %. It may be left out at larger sizes.
- The longest direction name fits on one line, and the four names on the dial clear the needle.

Finally, let TalkBack read the main screen, and try the compass on a real phone. An emulator cannot
show how accurate the sensors are.

## Share improvements between branches

Shared work goes to `feature/telugu` first and flows from there into every other language branch, here into
`feature/hindi`:

```sh
git switch feature/telugu
# fix, test, commit
git switch feature/hindi
git merge feature/telugu
./gradlew testDebugUnitTest lintDebug
```

- New text needs English and Telugu on `feature/telugu`. When it is merged, Git reports that
  `values-te/strings.xml` was deleted on one side and modified on the other. That is expected: the other
  apps have no Telugu. Remove it, add the text in the branch's own language, and finish the merge:

  ```sh
  git rm app/src/main/res/values-te/strings.xml
  # add the new text to values-hi/strings.xml
  git add app/src/main/res/values-hi/strings.xml
  git commit
  ```

  `TranslationsTest` and lint fail until the translation is there.
- If an edition file or `docs/images/screens.png` conflicts, keep the branch's own version. When the look of the app
  changes, every branch needs new pictures of its own app. Commit them on the branch first and merge afterwards.
- If shared work was done on another language branch, bring only those commits to `feature/telugu`:
  `git switch feature/telugu && git cherry-pick <commit>`. Keep shared and language changes in separate
  commits so that this is possible.
- Never merge another language branch into `feature/telugu`: it would turn the Telugu app into that one.

## Rules that keep every edition working

1. No text in Kotlin. Use `stringResource()`, or `companionStringResource()` for the second line.
2. An app has its own language and English, never a third.
3. `core/` and `sensor/` know nothing about languages. They deal in degrees and `CompassDirection`, and
   only the screens turn those into words.
4. Never test which language is active inside a screen. Put the difference into strings,
   `LanguageAppearance.kt` or `ScriptFonts`.
5. Never rename an `AppLanguage` entry, because its name is what is stored on people's phones.
6. Change the agreed wording only on purpose: the test of each app, such as `TeluguTextTest`, protects it.
7. Leave room for text to grow. Use `ButtonGroup`, wrapping rows and auto-sized lines instead of fixed
   widths.
