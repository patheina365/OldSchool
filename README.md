# OldSchool

Русская версия: [README.ru.md](README.ru.md)

Music player for old Android phones. It was written for a TCT/Alcatel MTC 960
running Android 2.3.6: a single ARMv6 core, a 240x320 screen, 207 MB of RAM.

The code is plain Java against the Android SDK, no Gradle and no AndroidX. The APK is about 43 KB.

## Features

- track list from `/sdcard/Music`: the MediaStore index plus a directory walk for files the index missed
- plays what Android 2.3 decodes: MP3, OGG Vorbis, WAV, AAC in M4A/MP4/3GP, AMR, MIDI
- `MediaPlayer` on `STREAM_MUSIC`, no effects, plays the files as they are
- now playing screen: album art, title and artist, seek bar, prev/play/next
- lock screen: notification with album art and buttons; the now playing screen opens over
  the keyguard when the screen wakes up during playback
- volume buttons: tap for a volume step, hold VOLUME_UP for the next track, hold VOLUME_DOWN for the previous one
- headset button: play/pause; playback pauses when the headphones are unplugged

## Build

Needs Android SDK build-tools 36.0.0, `platforms/android-10/android.jar` and JDK 21. Works on macOS and Linux;
set `ANDROID_HOME` if the SDK is not in a default location.

```bash
./build.sh                 # -> OldSchool.apk
```

## Install

```bash
adb install -r OldSchool.apk
```

## Controls

- tap a track in the list to play it and open the now playing screen
- prev / play-pause / next on the now playing screen and in the notification
- drag the seek bar to seek
- hold VOLUME_UP / VOLUME_DOWN to skip to the next / previous track
- tap VOLUME_UP / VOLUME_DOWN for a normal volume step

## Project layout

- `src/com/oldschool/player/MainActivity.java`: track list
- `src/com/oldschool/player/NowPlayingActivity.java`: now playing screen
- `src/com/oldschool/player/PlayerService.java`: MediaPlayer service, notification, lock screen
- `src/com/oldschool/player/PlayerActivity.java`: volume key long-press handling
- `src/com/oldschool/player/MusicLibrary.java`: MediaStore scan
- `src/com/oldschool/player/AlbumArt.java`: album art lookup and memory cache
- `src/com/oldschool/player/MediaButtonReceiver.java`: headset media button receiver
- `src/com/oldschool/player/Bg.java`: one background worker for scans and art
- `src/com/oldschool/player/Track.java`: track model
- `res/layout/`: activity_main, row_track, now_playing, notif_player
