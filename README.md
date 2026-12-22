# OldSchool

Fast music player for old Android phones. Built for the TCT/Alcatel MTC 960:
Android 2.3.6 (API 10), ARMv6, 240x320 ldpi, 207 MB RAM.

Plain Java, Android SDK only — no Gradle, no AndroidX, no third-party libraries.

## Features

- library from `/sdcard/Music` via the MediaStore index (fast, SQLite-backed)
- `MediaPlayer` on `STREAM_MUSIC`, no effects, plays the files as they are
- now playing screen: album art, title/artist, seek bar, prev/play/next
- lock screen: notification with album art and controls; the now playing screen
  appears over the keyguard when the screen turns on while playing
- volume keys: tap = volume step, hold VOLUME_UP = next track, hold VOLUME_DOWN = previous track
- headset media button: play/pause; pause when the headphones are unplugged

## Build

Requirements: Android SDK build-tools 36.0.0, `platforms/android-10/android.jar`, JDK 21.

```bash
./build.sh                 # -> OldSchool.apk
```

## Install

```bash
adb install -r OldSchool.apk
```

## Controls

- tap a track in the list -> plays it and opens the now playing screen
- prev / play-pause / next buttons on the now playing screen and in the notification
- drag the seek bar to seek
- hold VOLUME_UP / VOLUME_DOWN to skip to the next / previous track
- tap VOLUME_UP / VOLUME_DOWN for a normal volume step

## Project layout

- `src/com/oldschool/player/MainActivity.java` — track list
- `src/com/oldschool/player/NowPlayingActivity.java` — now playing screen
- `src/com/oldschool/player/PlayerService.java` — MediaPlayer service, notification, lock screen
- `src/com/oldschool/player/PlayerActivity.java` — volume key long-press handling
- `src/com/oldschool/player/MusicLibrary.java` — MediaStore scan
- `src/com/oldschool/player/AlbumArt.java` — album art lookup + memory cache
- `src/com/oldschool/player/MediaButtonReceiver.java` — headset media button receiver
- `src/com/oldschool/player/Bg.java` — one background worker for scans and art
- `src/com/oldschool/player/Track.java` — track model
- `res/layout/` — activity_main, row_track, now_playing, notif_player
