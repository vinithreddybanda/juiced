# JUICED — Android Music App Feature & Architecture Blueprint

> **Purpose:** A research-backed product and engineering reference for building Juiced, an open-source Android music streaming app.
>
> **Status:** Product blueprint only. This document does not prescribe an immediate implementation or claim that every upstream feature is available through every music provider.
>
> **Research snapshot:** 28 November 2026.

---

## 1. Product direction

Juiced should combine the strongest ideas from modern open-source music clients without becoming a clone of any one app.

The target is a **native, fast, personal, extensible music experience**:

- Android-first, Kotlin + Jetpack Compose.
- A dependable Media3 playback core.
- Provider adapters rather than hard-wiring the whole app to one catalogue.
- Local-first library, queue, history and preferences.
- Excellent discovery and a queue that respects the listener.
- A distinctive, expressive UI with polished motion and artwork-aware theming.
- Optional social, device-sync and external-service integrations.
- No mandatory account or backend for core playback.

### Product principles

1. **The listener owns the queue.** Recommendations may extend it, never silently rewrite manually queued tracks.
2. **Playback comes before spectacle.** Animations, blur and visualizers must not damage startup, battery or low-end-device performance.
3. **Local-first by default.** Likes, playlists, queue and history should remain useful offline.
4. **Provider-neutral domain.** Search results, tracks and playlists must not be tied to a single upstream API's response model.
5. **Transparent intelligence.** Explain why a song was suggested and let the user reset or pause personalization.
6. **Extensible, not over-engineered.** Start as a modular Android app. Do not require a cloud backend for features that can run on-device.
7. **Respect provider rules and music rights.** Unofficial endpoints are fragile and may be restricted by upstream terms. A working extractor is not permission to redistribute content.

---

## 2. Reference projects and what Juiced should learn

The projects below are references for ideas and architecture. Their feature sets, licenses, maintenance status and provider capabilities differ. Re-check each repository before copying code or depending on it.

| Project | Useful reference areas | Juiced takeaway |
|---|---|---|
| [SimpMusic](https://github.com/maxrave-dev/SimpMusic) | YouTube Music integration, Android playback, lyrics, library and discovery | Study the separation between catalogue access, stream resolution and playback |
| [Metrolist](https://github.com/MetrolistGroup/Metrolist) | Multi-platform architecture, playlist imports, lyrics providers, scrobbling, casting, device connection, Listen Together | A strong reference for integrations and ecosystem features |
| [Spotube](https://github.com/spotube/spotube) | Multi-source approach, plugin system, Jam sessions, Android Auto, extensibility | Provider/plugin boundaries and synced listening |
| [Namida](https://github.com/namidaco/namida) | Smart playlists, listening stats, year recap, search, cross-device sync, library tools | Local intelligence and deep library management |
| [Convx](https://github.com/ION-if/Music) | Compose + Media3, Liquid Glass UI, background playback, synced lyrics, Listen Together | Motion, player presentation and glass-surface experiments |
| [InnerTune](https://github.com/z-huang/InnerTune) | Android YouTube Music client architecture | Android-native catalogue/client reference |
| [OuterTune](https://github.com/OuterTune/OuterTune) | Local + remote library, queue and player feature ideas | Feature reference; check its current maintenance status |
| [Musify](https://github.com/gokadzev/Musify) | Offline library, playlist portability, lyrics and player controls | Practical user-facing features |
| [RiMusic](https://github.com/fast4x/RiMusic) | Discovery, customization, offline and listening features | Discovery presentation and personalization ideas |
| [LastWave Native](https://github.com/CrookNoah/LastWave-Native-spotify) | Kotlin/Compose, Media3, Last.fm and smart playlist concepts | Taste profile and external integrations |
| [SMusic](https://github.com/devxrohan/SMusic) | Multi-provider lyrics, music recognition, voice control, audio FX, playlist import and backups | Feature inspiration; validate implementation and licensing independently |

### Recent feature signals worth studying

- **Metrolist v14:** playlist import from several services, ListenBrainz and Last.fm scrobbling, device connection, remote playback, Listen Together, multiple lyrics providers, custom fonts, casting and Android Auto improvements.
- **Spotube v6:** Compose Multiplatform migration, Jam rooms with synced playback, a redesigned plugin manager, Kotlin plugin development and endless playback recommendations.
- **Namida 7.1.x:** cross-device sync, listening stats and year recap, rule-based smart playlists, improved search, import tools and extensive library controls.
- **Convx:** real backdrop blur, artwork-adaptive colors, spring-based motion, Media3 playback, synced karaoke lyrics and Listen Together.
- **SMusic:** music recognition, voice playback control, multiple player styles, audio effects, playlist import, backups, offline downloads and multi-source lyrics.

These are inspiration and research leads, not a promise that Juiced can reproduce proprietary service features or access restricted catalogues.

---

## 3. The feature universe

This is the complete idea pool. It is intentionally ambitious; implementation priority is defined later.

### A. Core listening

- Background playback with Android MediaSession.
- Lock-screen, notification, headset and Bluetooth controls.
- Gapless playback.
- Crossfade with configurable duration.
- ReplayGain / loudness normalization where metadata and processing permit.
- Sleep timer: end of track, fixed timer, or fade-out.
- Repeat-one, repeat-all and shuffle as independent controls.
- Queue persistence across process death and app restarts.
- Play next, add to queue, reorder and remove.
- Playback speed and pitch controls where appropriate.
- Audio output/device picker.
- Audio focus, noisy-output and route-change handling.
- Network-aware audio quality selection.
- Low-data mode.
- Resume playback after temporary network loss.
- Optional silence trimming for supported content.
- Per-track volume adjustment.
- Media session support for Android Auto and external controllers.

### B. Discovery and search

- Global search across tracks, artists, albums, playlists and local files.
- Search suggestions and recent searches.
- Typo-tolerant local search.
- Search filters by source, type, duration, date and availability when supported.
- Artist pages with albums, singles, top tracks and related artists.
- Album pages with release information and track order.
- Genre, mood, decade, language and activity discovery.
- New releases and trending sections where the provider exposes them.
- Similar tracks and artist radio.
- Seed-based radio from a track, artist, album or playlist.
- Endless queue continuation.
- Local library search even when offline.
- Search across enabled providers without duplicating results.

### C. Playlist intelligence

- Manual playlists with reorder, artwork and descriptions.
- Smart playlists based on saved rules.
- Auto-playlists: recently added, recently played, most played, never played, liked and skipped.
- Mood/genre playlists.
- Daily mix and weekly discovery mix.
- Decade, language and activity mixes.
- Playlist folders and pinned playlists.
- Playlist import from supported services or user-provided exports.
- M3U/PLS import and export.
- Versioned Juiced JSON backup format.
- Duplicate detection and merge.
- Playlist diff and restore.
- Preserve unmatched imported tracks for later matching.
- Playlist artwork collage generated from track covers.
- Shareable playlist links only if a suitable hosted or deep-link mechanism exists.

**Smart playlist rule examples**

- Liked tracks AND not played in the last 14 days.
- Played more than 5 times AND not skipped in the last 30 days.
- Added this month AND duration under 4 minutes.
- Genre contains a selected value AND language matches preference.
- Never played AND release date within the last year.

### D. Recommendation and next-song intelligence

Build a hybrid system instead of pretending to recreate Spotify's or YouTube Music's proprietary model.

**Candidate sources**

1. Provider-generated radio and related tracks.
2. Similar artists and albums.
3. User likes and saved playlists.
4. Local listening history.
5. Imported playlists and taste signals.
6. Optional scrobbling service history.
7. Context: session type, time, network and user-selected mood.

**Ranking signals**

- Explicit likes and saves.
- Play completion ratio.
- Early skips.
- Replays.
- Recent repetition penalty.
- Artist/album diversity.
- Genre/language affinity.
- Session context.
- User exclusions and blocked artists.
- Discovery novelty.

**Queue rules**

- Manual queue entries always outrank generated suggestions.
- Do not repeat the same track in a short window unless the user requests it.
- Avoid long runs from one artist or album.
- Mix familiar tracks with discovery candidates.
- Re-rank after meaningful listening events.
- Explain recommendations: “because you played…”, “similar artist”, “from this radio seed”.
- Allow “less like this”, “never play this artist” and “more discoveries”.
- Provide a reset-personalization control.

### E. Lyrics and sing-along

- Synced line-by-line lyrics.
- Word-by-word / karaoke highlighting when timed lyrics exist.
- Multiple lyrics providers behind a common interface.
- Provider fallback when one source has no result.
- Manual lyric correction and timing editor.
- Translation as an optional feature.
- Full-screen lyrics mode.
- Auto-scroll with manual scroll lock.
- Share a lyric line as an image card, subject to copyright limits.
- Lyrics cache for previously viewed tracks.
- Clear attribution and source metadata.

### F. Audio and DJ tools

- Equalizer with presets.
- User-created EQ presets.
- Bass enhancement and spatial widening only where technically sound.
- Per-track audio configuration.
- Loudness normalization.
- Crossfade and gapless transitions.
- DJ-style Automix based on BPM/key metadata where available.
- Optional pitch/speed adjustment.
- Audio visualizer with low-power mode.
- Turntable-style seek interaction as a cosmetic control.
- Output route and audio-device information.
- Audio effects must be implemented as real DSP/audio processors, not fake UI toggles.

**Important:** “Lossless” must only be displayed when the source format and actual playback path support it. Upsampling a lossy stream does not make it lossless.

### G. Music recognition and voice control

- Identify a song playing nearby using a legitimate recognition SDK/service or an optional self-hosted recognition engine.
- Search the identified track in enabled providers.
- Voice commands: play, pause, skip, search, like, add to playlist and start radio.
- Optional wake-word mode only with explicit user opt-in and clear microphone privacy behavior.
- Voice search should work without requiring a cloud AI assistant for basic commands.
- Show recognition confidence and offer alternate matches.

### H. Social listening

- Listen Together rooms.
- Host-controlled and shared-control modes.
- Invite by QR code, deep link or room code.
- Playback position synchronization.
- Host handoff.
- Reconnect after network loss.
- Room privacy: private, invite-only or public.
- Mute, remove and block controls.
- Text reactions and lightweight status, not a full social network initially.
- Optional Discord Rich Presence.
- Optional Last.fm / ListenBrainz scrobbling.

**Engineering reality:** synchronized playback needs a room coordinator/server or a peer protocol. A client-only implementation cannot reliably coordinate playback across remote networks.

### I. Device ecosystem

- Local network device pairing.
- Remote playback control between Juiced devices.
- Optional playback handoff.
- Cast support through supported protocols.
- DLNA / UPnP where compatible.
- Android Auto browsing and queue actions.
- Android TV navigation.
- Home-screen widgets.
- Quick Settings tile.
- App shortcuts.
- Bluetooth metadata and artwork.
- Optional desktop companion in a later phase.

### J. Library and personal archive

- Local device music scan through Android MediaStore.
- Remote and local tracks in one unified library with clear source labels.
- Folder browsing.
- Album/artist/genre pages.
- Tag editing for files where Android permissions allow it.
- Duplicate finder.
- Missing-file detection.
- Import/export library data.
- Backup and restore.
- Storage manager and cache controls.
- Download queue and retry.
- Smart storage limits.
- Offline availability indicators.
- Cross-device sync as an optional integration, not a core dependency.

### K. Personal stats and recap

- Top tracks, artists, albums and genres.
- Listening time by day/week/month/year.
- Listening streaks, with opt-out.
- Year in Review.
- Shareable recap cards.
- Most replayed track.
- Discovery ratio: familiar vs new music.
- Mood/genre trend over time, only if metadata supports it.
- Import listening history from supported exports.
- Local-first analytics and delete-history controls.

### L. Customization and identity

- Dark, light and system themes.
- Artwork-derived accent colors.
- Multiple player layouts.
- Customizable navigation tabs.
- Reorderable home sections.
- Custom fonts from user-selected files.
- Seek bar styles: classic, waveform-like, minimal.
- App icon variants.
- Custom gestures.
- Haptics settings.
- Reduced motion.
- Adaptive blur and opaque fallback.
- Compact and large layouts.
- Per-screen density preferences.

---

## 4. Recommended architecture

Start with a **modular monolith**. It is easier to ship and test than microservices, and it does not require a backend for ordinary playback.

### Suggested modules

```text
app/
  navigation/
  theme/
  dependency-injection/

core/
  model/
  common/
  designsystem/

data/
  local/
  remote/
  repository/

domain/
  repository/
  usecase/
  recommendation/

provider/
  youtube/
  localmedia/
  lyrics/
  scrobbling/

playback/
  service/
  queue/
  datasource/
  cache/

feature/
  home/
  search/
  player/
  queue/
  library/
  playlists/
  lyrics/
  stats/
  settings/

benchmark/
```

### Core provider contract

Each provider should declare capabilities. Do not assume that every source supports radio, downloads, lyrics, playlist editing or stream resolution.

```kotlin
interface MusicProvider {
    val id: ProviderId
    val capabilities: ProviderCapabilities

    suspend fun search(query: String): List<CatalogItem>
    suspend fun getTrack(id: ProviderTrackId): TrackDetails?
    suspend fun getArtist(id: ProviderArtistId): ArtistDetails?
    suspend fun getAlbum(id: ProviderAlbumId): AlbumDetails?
    suspend fun resolveStream(id: ProviderTrackId): ResolvedStream
    suspend fun getRelated(id: ProviderTrackId): List<CatalogItem>
}
```

### Domain model rules

- Use a stable Juiced track ID plus provider-specific opaque IDs.
- Do not use title + artist as the primary key.
- Keep catalogue metadata separate from resolved playback URLs.
- Treat resolved URLs as temporary transport data.
- Store queue intent and playlist entries, not provider response objects.
- Keep provider-specific DTOs inside their adapter module.
- Model unavailable, restricted, deleted and temporarily failed tracks distinctly.

### Recommended Android stack

| Area | Recommended choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Playback | AndroidX Media3 ExoPlayer |
| Background playback | MediaSessionService |
| State | Coroutines + Flow |
| Local database | Room |
| Preferences | DataStore |
| Networking | OkHttp + Kotlin serialization |
| Images | Coil |
| DI | Hilt or Koin; choose one |
| Tests | JUnit, MockWebServer, coroutine tests, Compose UI tests |
| Build | Gradle Kotlin DSL + GitHub Actions |

---

## 5. Streaming pipeline: keep the boundaries clean

A music app has three different jobs:

1. **Catalogue discovery:** find the song and its metadata.
2. **Stream resolution:** obtain a currently playable media representation.
3. **Playback:** buffer, decode, seek, route audio and maintain the session.

Conceptual flow:

```text
Search / Browse
      |
      v
Provider catalogue adapter
      |
      v
Normalized Track + ProviderTrackId
      |
      v
Stream resolver (just in time)
      |
      v
ResolvedStream (URI, MIME, headers, expiry hints)
      |
      v
Media3 ExoPlayer / DataSource
      |
      v
MediaSessionService + notification + lock screen
```

### Streaming reliability requirements

- Resolve streams at play time; do not persist temporary URLs as permanent track data.
- Handle expired URLs and bounded refresh attempts.
- Inspect MIME type, codec, bitrate and stream format.
- Handle HTTP range requests where required.
- Classify authentication, rate-limit, forbidden, timeout and server errors.
- Retry transient failures with bounded exponential backoff and jitter.
- Never let next-track preloading interrupt the currently playing track.
- Cache artwork and metadata separately from audio.
- Make offline downloads explicit and separate from transient playback cache.
- Keep provider-specific authentication and request logic isolated.

### YouTube Music / InnerTube caution

InnerTube is an unofficial, undocumented interface, not a stable public streaming API. Request formats and client requirements can change. Some YouTube clients and media requests may require Proof of Origin tokens or other client-specific handling. These requirements are not universal and must be checked against current upstream behavior.

Do not hard-code reusable tokens, claim a universal bypass, or assume a stream URL is permanent. Isolate this integration behind a provider adapter and review service terms, copyright obligations and distribution policies before release.

Reference: [yt-dlp PO Token Guide](https://github.com/yt-dlp/yt-dlp/wiki/PO-Token-Guide).

---

## 6. Queue and recommendation design

The queue should be a first-class domain feature, not a mutable list hidden inside a screen.

### Queue entry model

```kotlin
data class QueueEntry(
    val id: String,
    val trackId: JuicedTrackId,
    val origin: QueueOrigin,
    val addedBy: QueueActor,
    val isManual: Boolean,
    val recommendationReason: String?,
    val position: Long
)
```

### Candidate generation

Generate candidates from multiple sources:

- Provider radio.
- Related tracks.
- Similar artists.
- User playlists and likes.
- Local history.
- New or unexplored catalogue items.
- Optional imported/scrobbled taste data.

### Initial heuristic ranking

```text
score(candidate) =
    taste_similarity
  + provider_relevance
  + session_context_fit
  + artist_affinity
  + playlist_coherence
  + discovery_bonus
  - recent_repeat_penalty
  - early_skip_penalty
  - user_exclusion_penalty
```

Start with transparent heuristic weights. Tune with replay tests and opt-in feedback. Do not claim this is equivalent to a commercial service's proprietary recommendation system.

### Learning signals

| Event | Initial interpretation |
|---|---|
| Like / save | Strong positive signal |
| Add to playlist | Strong positive signal |
| Long listen / high completion | Positive signal |
| Replay | Strong positive signal, capped to prevent loops |
| Very early skip | Negative signal, but not proof of dislike |
| Hide artist / “less like this” | Explicit negative signal |
| Manual queue addition | Strong intent for this session |

### Diversity rules

- Limit repeated tracks and recent artists.
- Avoid too many tracks from the same album.
- Balance familiarity and exploration.
- Respect playlist/album order when the user starts an album.
- Preserve manual queue entries above generated continuation.
- Recompute only when meaningful events occur, not on every UI recomposition.

---

## 7. Modern UI and interaction direction

Juiced should have a recognizable design language rather than a pile of copied player screens.

### Visual direction

- High-contrast dark and light themes.
- Strong typography and readable metadata.
- Large album artwork with subtle adaptive color.
- Crisp geometry with selective rounded touch surfaces.
- Real backdrop blur only where it communicates depth.
- Opaque fallback for low-end devices and accessibility.
- Spring motion for meaningful transitions, not constant bouncing.
- Fast, direct navigation and clear hierarchy.
- No decorative elements that reduce content density or legibility.

### Core screens

| Screen | Must-have behavior |
|---|---|
| Home | Continue listening, mixes, recent items, discovery and quick radio |
| Search | Fast suggestions, filters and mixed provider/local results |
| Now Playing | Artwork, controls, lyrics, queue and output picker |
| Queue | Reorder, play next, remove, generated continuation |
| Library | Likes, playlists, downloads, local files and history |
| Artist | Top tracks, albums, related artists and radio |
| Album | Ordered tracks and album-level actions |
| Playlist | Edit, reorder, share/export and start radio |
| Stats | Listening insights, trends and recap |
| Settings | Provider controls, privacy, audio, appearance and storage |

### Motion and polish

- Shared-element artwork transition between mini-player and full player.
- Gesture-based queue access.
- Smooth seek interaction with haptics.
- Artwork palette transition when tracks change.
- Blur/fade behind top and bottom chrome while scrolling.
- No sharp status-bar content collision; apply insets to content, not the background.
- Respect Android edge-to-edge requirements.
- Reduce expensive effects during fast scrolling.
- Support reduced-motion and battery-saver modes.

---

## 8. Privacy, security and licensing

- Keep listening history and taste profile on-device by default.
- Make scrobbling, social rooms, sync and diagnostics opt-in.
- Never log cookies, authorization headers, tokens or signed stream URLs.
- Store secrets with Android Keystore-backed encryption where appropriate.
- Provide clear history reset, export and delete controls.
- Do not ask users to give Juiced their third-party account passwords.
- Use official/authorized APIs where available.
- Review upstream terms before using unofficial endpoints.
- Check each reference project's license before reusing code.
- Preserve notices and attribution where required.
- Maintain a third-party notices file and dependency inventory.
- Do not reuse logos, screenshots or distinctive branding without permission.

---

## 9. Build order: ambition without chaos

### Phase 0 — Foundation

- Android project structure.
- Theme and navigation.
- CI build and APK artifact.
- Logging and crash-safe startup.
- Basic unit-test setup.

**Exit:** reproducible build and installable APK.

### Phase 1 — Playback core

- Media3 player.
- MediaSessionService.
- Notification and lock-screen controls.
- Queue controller.
- Audio focus and Bluetooth handling.
- Local test audio source.

**Exit:** reliable background playback before remote streaming is introduced.

### Phase 2 — Provider and search

- Provider interface and capability model.
- Search and metadata mapping.
- Stream resolver.
- Error classification and URL refresh.
- Provider smoke tests.

**Exit:** provider failure cannot crash or corrupt the player.

### Phase 3 — Library

- Room database.
- Likes and manual playlists.
- History and queue persistence.
- Local MediaStore library.
- Backup and restore.

**Exit:** library remains useful offline.

### Phase 4 — Discovery

- Related tracks and radio.
- Candidate generation.
- Local ranking.
- Smart playlists.
- Diversity and repetition controls.

**Exit:** recommendations are explainable and never override manual queue entries.

### Phase 5 — Premium listening

- Lyrics providers.
- Crossfade and gapless.
- Sleep timer.
- Equalizer integration.
- Artwork transitions and polished player.
- Widgets and Android Auto.

**Exit:** features remain stable on low-memory devices.

### Phase 6 — Differentiators

- Listen Together.
- Device Connect / remote playback.
- Playlist import from additional services.
- Recognition and voice commands.
- Year recap and advanced stats.
- Optional cross-device sync.

**Exit:** each integration is isolated, permissioned and independently disableable.

---

## 10. Feature priority matrix

| Priority | Feature group | Why |
|---|---|---|
| P0 | Stable playback, queue, search, local library | The app must work before it can be impressive |
| P0 | Likes, playlists, history, backup | User ownership and continuity |
| P1 | Radio, related tracks, smart playlists | Core discovery experience |
| P1 | Lyrics, crossfade, sleep timer, artwork-aware player | High-value listening polish |
| P1 | Import/export and offline support | Portability and reliability |
| P2 | Scrobbling, Android Auto, widgets, casting | Ecosystem reach |
| P2 | Listen Together and Device Connect | Differentiating social/device features |
| P3 | Voice assistant, recognition, advanced DSP | Higher complexity; validate demand |
| P3 | Cloud sync and social profiles | Backend/privacy burden; defer until justified |

---

## 11. Quality gates

### Playback quality

- No player recreation on ordinary recomposition.
- Background playback survives screen-off and navigation.
- Notification, lock-screen and headset actions work.
- Audio focus and noisy-output events are handled.
- Stream expiry and network loss recover within bounded retries.
- Next-track preload failures do not interrupt current playback.
- Queue order remains deterministic.

### Recommendation quality

- Manual queue always wins.
- No accidental duplicates.
- Recent skips and exclusions are respected.
- Artist/album diversity is measured.
- Recommendation reasons are available.
- Personalization can be paused, reset and deleted.
- Offline tests verify expected ranking behavior.

### UI quality

- No status-bar overlap.
- No blocking network work on the main thread.
- Stable scrolling and image memory limits.
- Blur and visualizers degrade gracefully.
- Accessibility contrast and touch targets pass.
- Low-end devices remain responsive.

### Release quality

- CI builds debug and release variants.
- Dependency and license inventory is maintained.
- No secrets in repository history.
- Provider smoke tests run independently.
- Changelog and migration notes accompany releases.
- Crash and playback regression tests are checked before release.

---

## 12. Final recommendation

The strongest Juiced direction is:

- **SimpMusic + Metrolist:** study catalogue integration, InnerTube separation and the practical realities of stream resolution.
- **Spotube:** study provider extensibility, plugin boundaries and synced listening.
- **Namida:** study smart playlists, library intelligence, stats and data portability.
- **Convx:** study modern player motion and glass surfaces, while keeping performance first.
- **Musify / RiMusic / InnerTune:** study practical Android music-player flows and offline/library behavior.
- **SMusic:** explore recognition, voice control, multi-source lyrics and DSP ideas as later differentiators.

Do not copy all features blindly. Build a stable playback and library foundation, then layer discovery and social features on top.

**Juiced should feel modern because it is fast, personal and thoughtfully engineered — not because every screen is animated.**

---

## Research links

### Main project references

- [SimpMusic](https://github.com/maxrave-dev/SimpMusic)
- [Metrolist](https://github.com/MetrolistGroup/Metrolist)
- [Spotube](https://github.com/spotube/spotube)
- [Namida](https://github.com/namidaco/namida)
- [Convx](https://github.com/ION-if/Music)
- [InnerTune](https://github.com/z-huang/InnerTune)
- [OuterTune](https://github.com/OuterTune/OuterTune)
- [Musify](https://github.com/gokadzev/Musify)
- [RiMusic](https://github.com/fast4x/RiMusic)
- [LastWave Native](https://github.com/CrookNoah/LastWave-Native-spotify)
- [SMusic](https://github.com/devxrohan/SMusic)

### Technical references

- [AndroidX Media3](https://developer.android.com/media/media3)
- [Media3 sessions and background playback](https://developer.android.com/media/media3/session)
- [Android background playback guidance](https://developer.android.com/media/media3/exoplayer)
- [yt-dlp PO Token Guide](https://github.com/yt-dlp/yt-dlp/wiki/PO-Token-Guide)

### Verification note

This blueprint is a synthesis of public repository descriptions, release notes and official Android documentation available at the research snapshot. Feature availability can change. Star counts are intentionally omitted because they fluctuate and are not a reliable quality metric. Architecture recommendations and feature proposals are Juiced-specific design decisions, not claims about private internals of the referenced applications.
