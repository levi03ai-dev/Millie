# Millie

**A free, open-source YouTube Music client for Android (`com.millie.music`), based on [Echo Music](https://github.com/EchoMusicApp/Echo-Music) under GPL-3.0.**

Millie preserves the full feature set of Echo Music — ad-free streaming, synchronized word-by-word lyrics, offline downloads, Material You & Apple-inspired players, Audio Lab (EQ/AutoEq/Spatial/USB DAC), Echo Find audio recognition, Listen Together, Android Auto, Google Cast, Spotify playlist import, local media playback, Listening Stats & Wrapped, and home-screen widgets.

> **Upstream Attribution:** Millie is imported from [`EchoMusicApp/Echo-Music`](https://github.com/EchoMusicApp/Echo-Music) (commit `85e1597`, *fix(db): keep custom song covers when an album refreshes (#1240)*) and is licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [`LICENSE`](LICENSE) for full terms.

---

## Screenshots

<div align="left">
  <table style="margin: 0 auto; border-collapse: collapse;">
    <tr>
      <td align="center" style="padding: 15px; border: none;">
        <b>Home Screen</b><br><br>
        <img src="Screenshots/Home.png" alt="Home Screen" width="220" style="border-radius: 12px;"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Material Player</b><br><br>
        <img src="Screenshots/Material%20you%20music%20page.png" alt="Material Player" width="220" style="border-radius: 12px;"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Apple Style Player</b><br><br>
        <img src="Screenshots/Apple%20inspired%20music%20page.png" alt="Apple Style Player" width="220" style="border-radius: 12px;"/>
      </td>
    </tr>
    <tr>
      <td align="center" style="padding: 15px; border: none;">
        <b>Synchronized Lyrics</b><br><br>
        <img src="Screenshots/lyrics.png" alt="Synchronized Lyrics" width="220" style="border-radius: 12px;"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Search & Explore</b><br><br>
        <img src="Screenshots/search%20page.png" alt="Search & Explore" width="220" style="border-radius: 12px;"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Music Library</b><br><br>
        <img src="Screenshots/library.png" alt="Music Library" width="220" style="border-radius: 12px;"/>
      </td>
    </tr>
  </table>
</div>

---

## Key Features

- **Streaming & Playback** — Ad-free YouTube Music streaming, background playback, audio/video switching, offline downloads, crossfade & gapless playback, Mix (Beta), sleep timer, silence skipping, audio normalization, SponsorBlock, Android Auto, Google Cast, local media playback, and lossless/320 kbps extension support.
- **Audio Lab** — Equalizer & AutoEq headphone correction profiles, spatial audio (8D reverb, stereo widening, crossfeed, bass boost, virtualizer), and USB DAC bit-perfect output.
- **Discovery & Recognition** — Audio recognition, on-device smart queue engine, Music DNA (Genius & Wikipedia track backstories), charts, podcasts, moods, and genres.
- **Synchronized Lyrics** — Word-by-word lyrics across LRCLIB, BetterLyrics, KuGou, Paxsenix, YouLyPlus, Unison, and SimpMusic, with romanization and optional AI translation.
- **Integrations** — Last.fm & ListenBrainz scrobbling, Discord Rich Presence, Listen Together synced sessions, Spotify playlist import, M3U/CSV import, backup/restore, Odesli sharing, and ringtone setting.
- **Personalization** — Material You & Apple-inspired player UIs, Canvas animations, listening stats & Wrapped recap, home-screen widgets (including vinyl/turntable styles), blocked artists, and ambient mode.

---

## Building from Source

### Prerequisites

- **JDK 21**
- **Android SDK** (API 36/37) & **Android NDK `28.2.13676358`**
- Android Studio (recommended) or Gradle CLI

### Steps

```bash
git clone https://github.com/levi03ai-dev/Millie.git
cd Millie
cp local.properties.template local.properties
# Edit local.properties and set sdk.dir=/path/to/your/android/sdk
./gradlew assembleUniversalFossDebug
```

For the GMS build (with Google Cast / Firebase when `app/google-services.json` is provided):

```bash
./gradlew assembleUniversalGmsDebug
```

See [`SETUP.md`](SETUP.md) for optional Firebase, release signing, and AI translation configuration.

### Identity & Rebrand Notes

- **Android `applicationId`:** `com.millie.music` (`.debug` suffix on debug builds)
- **Gradle root project:** `Millie`
- **App name:** `Millie`
- **Internal Kotlin namespace:** Intentionally kept as `echo.music.iad1tya` to preserve compatibility with Room database migrations, JNI/C++/Rust DSP bindings, Hilt DI, ProGuard rules, and upstream merges from `EchoMusicApp/Echo-Music`.

---

## Credits & Special Thanks

Millie is based on **[Echo Music](https://github.com/EchoMusicApp/Echo-Music)** (`EchoMusicApp/Echo-Music`, GPL-3.0) and inherits its foundation from these open-source projects:

| Project | Description |
| :--- | :--- |
| **[Echo Music](https://github.com/EchoMusicApp/Echo-Music)** | Upstream codebase imported into Millie (GPL-3.0) |
| **[Metrolist](https://github.com/MetrolistGroup/Metrolist)** | Foundational inspiration and architecture reference |
| **[Vivi Music](https://github.com/vivizzz007/vivi-music)** | Spotify authentication architecture and token implementation |
| **[ArchiveTune](https://github.com/koiverse/ArchiveTune)** | Material You UI inspiration |
| **[Better Lyrics](https://better-lyrics.boidu.dev/)** | Lyrics enhancement and synchronization |
| **[SimpMusic](https://github.com/maxrave-dev/SimpMusic)** | Lyrics implementation reference |
| **[Music Recognizer](https://github.com/aleksey-saenko/MusicRecognizer)** | Audio recognition |
| **[BravePipe](https://github.com/bravepipeproject/BravePipe)** | Decryption handling and backup playback engine |
| **[YumaPlayer](https://github.com/MuwMx/YumaPlayer)** | Mix (Beta): blend styles, effects, equalizer |
| **[ClubCraft](https://github.com/beneaze/ClubCraft)** | Mix (Beta): song structure and club blend placement |
| **[automix-engine](https://github.com/VertexSelection/automix-engine)** | Mix (Beta): transition placement |
| **[Mixxx](https://github.com/mixxxdj/mixxx)** | Mix (Beta): three-band DJ equalizer design |
| **[Beat This!](https://github.com/CPJKU/beat_this)** | Mix (Beta): beat and bar detection |
| **[Silero VAD](https://github.com/snakers4/silero-vad)** | Mix (Beta): voice detection |

---

## Legal Disclaimer & License

- Millie is free, open-source software provided **"AS IS"** without warranty of any kind.
- It does not host, upload, distribute, or store copyrighted audio/video files on its own servers. Users are responsible for complying with local laws and platform Terms of Service.
- Licensed under **[GNU General Public License v3.0 (GPL-3.0)](LICENSE)**.
