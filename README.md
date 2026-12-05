# Grübl

A five-letter word guessing game for Android. Unlimited rounds, no ads, no accounts, no network access.

Guess the hidden five-letter word in six tries. After each guess, tiles show:

- **teal**: the letter is in the right spot
- **amber**: the letter is in the word but in a different spot
- **grey**: the letter is not in the word

Stats (played, win %, streaks, guess distribution) and the round in progress are saved on the device.

Settings (⚙ in the top bar):

- **Show letter counts**: a small number on a teal or amber tile shows how often that letter appears
  in the word, if it's more than once (e.g. a small 2 on the P in APPLE).

Key clicks and vibration follow the phone's settings ("Touch sounds" / "Touch feedback"). Apart
from that the app plays no audio and never requests audio focus, so music or podcasts in other
apps keep playing undisturbed.

## Tech

- Kotlin + Jetpack Compose (Material 3, dynamic colours on Android 12+)
- minSdk 26 (Android 8.0), targetSdk 35

## Word lists

- `app/src/main/assets/guesses.txt`: all 8,636 five-letter words of the public-domain
  [ENABLE](https://github.com/dolph/dictionary) word list, accepted as guesses.
- `app/src/main/assets/answers.txt`: 1,400 common words, taken from the 20k most frequent English
  words ([google-10000-english](https://github.com/first20hours/google-10000-english)) intersected
  with ENABLE. Plurals, past tenses and profanity are removed. Answers don't repeat until the whole
  list has been played.

## Build & install

You need JDK 17+ and the Android SDK (platform 35, build-tools 35).

```sh
./gradlew test               # unit tests for the game logic
./gradlew installDebug       # install on a USB-connected phone (USB debugging on)
./gradlew assembleRelease    # small, minified APK: app/build/outputs/apk/release/app-release.apk
```

The release APK can be copied to any phone and installed directly ("install unknown apps").

## Signing

Builds are signed with a personal release key, configured in `keystore.properties` in the project
root (not in version control):

```properties
storeFile=/absolute/path/to/gruebl-release.jks
storePassword=...
keyAlias=gruebl
keyPassword=...
```

Android only installs an update over an existing install if it is signed with the same key, so
keep the keystore and its password backed up. Without `keystore.properties` the build falls back to
the machine's debug key.
