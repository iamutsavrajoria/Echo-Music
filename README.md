# Aria

Aria is a free, open-source music player for Android that streams from YouTube Music and gets its Home recommendations from your Spotify taste. It brings together the best ideas from existing open-source players in one app.

Developed by [iamutsavrajoria](https://github.com/iamutsavrajoria).

## Features

- **Spotify-powered Home.** Connect a free Spotify account (no Premium needed) and Home shows your recommendations, top tracks and artists, Spotify playlists and new releases. Songs play through YouTube Music.
- **Ad-free streaming** with background playback, offline downloads, crossfade and a data saver mode.
- **Synced lyrics** from several providers, with word-by-word timing and translation.
- **Library tools:** playlist folders, multi-select to delete or move playlists, and a grid/list toggle.
- **Song details** from the 3-dot menu of any song.
- **Song recognition**, an equalizer, home-screen widgets, Android Auto and casting.
- **App icons:** choose your launcher icon in Settings → App icon.

## Download

Every push to `main` builds a signed release APK on GitHub Actions. Open **Actions → Android CI → latest run → Artifacts → Aria-APK**, unzip it and install the APK.

## Building

Requirements: JDK 21 and the Android SDK.

```
./gradlew assembleUniversalFossRelease
```

The APK lands in `app/build/outputs/apk/`.

## Credits

Aria builds on other open-source projects. See [CREDITS.md](CREDITS.md).

## Disclaimer

Aria does not host any media. It is a client for publicly available YouTube Music content and is not affiliated with YouTube, Google or Spotify. Please support artists, for example with a YouTube Music Premium or Spotify Premium subscription.

## License

Aria is licensed under the [GNU General Public License v3.0](LICENSE). Any distributed modified version must also be released under GPL-3.0 with its source code.
