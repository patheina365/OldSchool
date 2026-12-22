# OldSchool

English version: [README.md](README.md)

Музыкальный плеер для старых Android-телефонов. Писался под TCT/Alcatel MTC 960
с Android 2.3.6: одно ядро ARMv6, экран 240x320, 207 МБ оперативной памяти.

Код — обычная Java под Android SDK, без Gradle и AndroidX. APK весит около 43 КБ.

## Возможности

- список треков из `/sdcard/Music`: индекс MediaStore плюс обход каталога для файлов, которых в индексе нет
- играет то, что умеет Android 2.3: MP3, OGG Vorbis, WAV, AAC в M4A/MP4/3GP, AMR, MIDI
- `MediaPlayer` на `STREAM_MUSIC`, без эффектов, файлы играют как есть
- экран «сейчас играет»: обложка, название и исполнитель, полоса перемотки, назад/играть/вперёд
- экран блокировки: уведомление с обложкой и кнопками; при включении экрана во время
  воспроизведения поверх блокировки открывается экран «сейчас играет»
- кнопки громкости: нажатие — шаг громкости, удержание VOLUME_UP — следующий трек,
  удержание VOLUME_DOWN — предыдущий
- кнопка гарнитуры: играть/пауза; при отключении наушников воспроизведение встаёт на паузу

## Сборка

Нужны Android SDK build-tools 36.0.0, `platforms/android-10/android.jar` и JDK 21. Сборка идёт на macOS и Linux;
если SDK стоит не в стандартном месте, задайте `ANDROID_HOME`.

```bash
./build.sh                 # -> OldSchool.apk
```

## Установка

```bash
adb install -r OldSchool.apk
```

## Управление

- нажатие на трек в списке запускает его и открывает экран «сейчас играет»
- кнопки назад / играть-пауза / вперёд на экране и в уведомлении
- перемотка перетаскиванием полосы
- удержание VOLUME_UP / VOLUME_DOWN — следующий / предыдущий трек
- нажатие VOLUME_UP / VOLUME_DOWN — обычный шаг громкости

## Структура проекта

- `src/com/oldschool/player/MainActivity.java`: список треков
- `src/com/oldschool/player/NowPlayingActivity.java`: экран «сейчас играет»
- `src/com/oldschool/player/PlayerService.java`: сервис с MediaPlayer, уведомление, экран блокировки
- `src/com/oldschool/player/PlayerActivity.java`: обработка удержания кнопок громкости
- `src/com/oldschool/player/MusicLibrary.java`: чтение библиотеки через MediaStore
- `src/com/oldschool/player/AlbumArt.java`: поиск обложек и кэш в памяти
- `src/com/oldschool/player/MediaButtonReceiver.java`: приём кнопок гарнитуры
- `src/com/oldschool/player/Bg.java`: один фоновый поток для сканирования и обложек
- `src/com/oldschool/player/Track.java`: модель трека
- `res/layout/`: activity_main, row_track, now_playing, notif_player
