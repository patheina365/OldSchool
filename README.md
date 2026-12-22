# OldSchool

Fast music player for old Android phones: Android 2.3.6 (API 10), ARMv6, 240x320 ldpi.

## Features

- library from `/sdcard/Music` via the MediaStore index (fast, SQLite-backed)
- `MediaPlayer` on `STREAM_MUSIC`, no effects, plays the files as they are
- now playing screen: album art, title/artist, seek bar, prev/play/next
- lock screen: notification with album art and controls; the now playing screen
  appears over the keyguard when the screen turns on while playing
- volume keys: tap = volume step, hold VOLUME_UP = next track, hold VOLUME_DOWN = previous track

## Build

No Gradle (AGP needs minSdk >= 24). Needs Android SDK build-tools 36 and
`platforms/android-10/android.jar`, plus JDK 21.

```bash
./build.sh                 # -> OldSchool.apk
adb install -r OldSchool.apk
```

## Layout

- `src/com/oldschool/player/MainActivity.java` — track list
- `src/com/oldschool/player/NowPlayingActivity.java` — now playing screen
- `src/com/oldschool/player/PlayerService.java` — MediaPlayer service, notification, lock screen
- `src/com/oldschool/player/PlayerActivity.java` — volume key long-press handling
- `src/com/oldschool/player/MusicLibrary.java` — MediaStore scan
- `src/com/oldschool/player/AlbumArt.java` — album art lookup + memory cache

