# Netra Player full audit and implementation plan — 8 December 2026

## Scope and evidence

Repository: `prayagi-store-and-services/netra-player`  
Reviewed base: `main`, commit `84ea6f4ccd613fc07eeb5ff06930d0820e32ec4c`  
Published release: `v1.1.24`, versionCode 40 (30 November 2026).  
Implementation branch: `feature/netra-player-audio-experience-2026-12`

This is a source and repository audit. It is not a physical-device certification. The repository contains unit and instrumentation tests, but this review did not run them locally. CI and real-device checks must be evaluated on the exact PR head before merge or release.

## Executive finding

Netra Player is not an empty or wholly broken player. It already uses AndroidX Media3 ExoPlayer with a MediaSessionService, supports local audio/video selection, folder queueing, per-item audio-only mode, SRT subtitle selection, gestures, PiP, and a device-dependent Android Virtualizer effect. The central gap is not simply missing playback code: it is incomplete media-library breadth, limited audio processing, and insufficient evidence that the requested screen-off / screen-on experience works across OEMs and process recreation.

The most important distinction: the current "Stadium Sound" is an Android `Virtualizer` effect. That can widen or spatialize perceived output on supported devices, but it is not a custom binaural HRTF renderer and does not guarantee a stable virtual sound source at a specified 3D location. Do not advertise head-tracked or true positional 3D audio until a suitable renderer and physical headphone tests exist.

The requested "MP3 Mode" should be implemented as **audio-only playback of the current video's audio track**, not as an MP3 file conversion. The existing Media3 player already disables the video track for this mode, preserving the same media item and timeline. No MP3 file is created.

## Existing architecture verified in source

- Kotlin + Jetpack Compose UI.
- AndroidX Media3 ExoPlayer, Media3 UI and Media3 Session.
- A single ExoPlayer is owned by `PlaybackService : MediaSessionService`; the activity connects using a MediaController.
- Foreground service type is `mediaPlayback`; MediaSession supplies Android media controls.
- Local files are selected through Android's Storage Access Framework; no broad storage permission is declared.
- Minimum Android API 26, target API 36, compile API 36.1.
- Current branch manifest permissions: MODIFY_AUDIO_SETTINGS, POST_NOTIFICATIONS, FOREGROUND_SERVICE and FOREGROUND_SERVICE_MEDIA_PLAYBACK. INTERNET and ACCESS_NETWORK_STATE have been removed on this branch; verify the merged manifest in CI before release.
- Current published release reported by GitHub Releases: v1.1.24, versionCode 40.

## Feature comparison: MX Player, VLC and Netra Player

This is a capability comparison, not a claim that Netra should copy proprietary code, branding, assets or implementation.

| Capability | MX Player | VLC for Android | Netra Player source review |
|---|---|---|---|
| Local video/audio | Core feature | Core feature | Implemented through Media3; device codec coverage varies |
| Hardware acceleration / decoder controls | HW+ and multi-core decoding advertised | Broad codec support through VLC engine | Media3 + Android platform decoders; no separate HW+ decoder |
| Folder/media library | Local video browsing | Audio/video library and folder browsing | Selected SAF folder and paged list; no full automatic media library |
| Gestures | Pinch zoom/pan and subtitle gestures | Brightness/volume/seek gestures | Brightness/volume/seek and double-tap seek; pinch zoom not verified |
| Subtitle support | Strong subtitle feature set | Multi-track subtitles, subtitle delay and broad formats | SRT external picker in current source; VTT/SSA/ASS pending/unmerged PR work; delay/styling absent |
| Multi-audio tracks | Supported | Supported | Media3 track selection UI present |
| Audio equalizer | Not used here as a distinguishing official listing claim | Built-in equalizer and filters | No app-owned multi-band equalizer found |
| Background audio | Product behavior varies by media mode | Audio player and headset controls | MediaSessionService; explicit background policy present |
| Video-to-audio mode | Not treated as an MP3 conversion | Audio playback supported | Per-item video-track disable exists; screen-off policy interaction needed correction |
| Headphone spatial effect | Not a verified parity claim in this audit | Not a verified parity claim in this audit | Android Virtualizer only; not a custom HRTF/positional engine |
| Picture-in-picture | Advertised via optional overlay permission | Pop-up/PiP player documented | Android PiP integration present |
| Network streams / NAS / SMB | Not assessed from official listing used here | Network streams and shares are advertised | Missing: no app-owned URL/stream/NAS/SMB browser |
| Playlists / favourites / history | Product feature breadth | Audio library and playlist-style library | User playlists and favourites missing; one-item LastPlayed resume only |
| Playback speed / sleep timer | Not confirmed from official listing used here | 0.25x–4x speed and sleep timer documented | App-owned speed and sleep timer not found |
| Android TV | Not the focus of this comparison | Supported | TV branches and tests exist; physical D-pad acceptance unverified |

Official comparison references:
- MX Player official listing: https://play.google.com/store/apps/details?id=com.mxtech.videoplayer.ad
- VLC for Android official listing: https://play.google.com/store/apps/details?id=org.videolan.vlc
- VLC Android video-player controls documentation: https://docs.videolan.me/vlc-android-user/video/video_player.html

## Source-level findings

### P0 — Playback contract and lifecycle

1. `AudioOnlyMode` stores a per-media-item boolean in app-private SharedPreferences and disables only the video track. This is the correct basis for a video-to-audio mode without transcoding.
2. `MainActivity` already disables video track selection while the activity is stopped and re-enables it on foreground return when the user did not select audio-only mode.
3. `BackgroundPlayback` also had a global Pause/Stop policy. Before this branch, that global policy could pause or stop the player even when the user had deliberately selected audio-only mode for the current video. This conflicted with the requested MP3-mode promise.
4. `LastPlayed` stored only one last-selected item. Position was saved on activity stop and service destruction, but not checkpointed periodically during uninterrupted playback. A process kill that bypassed service destruction could lose the most recent position.
5. Existing instrumentation tests covered audio-only toggle, activity recreation and queue transitions; a separate background-policy device test covered pause/stop. The combined acceptance path — choose audio-only, turn screen off, keep audio advancing, turn screen on and restore video at the same timeline — needs a dedicated end-to-end device test.

### P1 — Headphone sound

1. `HeadphoneEffect` attaches Android `Virtualizer` to the player's audio session and checks wired, Bluetooth, USB and BLE headset output types.
2. The current preference was held only in a process-local boolean. A service/process recreation reset the toggle to OFF.
3. The effect strength was set to maximum. This is not a safe basis for a quality promise; the audible result varies by device, headset, vendor audio effects and source mix.
4. No HRTF renderer, source-position control, head tracking integration or headphone acoustic acceptance suite was found.
5. A separate equalizer is absent.

### P1 — Media library and controls

- Current source uses user-picked files and a selected folder, with a 1000-item cap and alphabetical ordering.
- No persistent user-created playlist store or favourites implementation was found on main.
- `LastPlayed` is a single-item resume record, not a per-file recent-history database.
- Existing source supports SRT subtitle picker; subtitle delay and styling controls were not found.
- No app-owned playback-speed or sleep-timer controls were found.
- Network stream, NAS/SMB and Chromecast support were not found.
- PiP and touch gestures exist, but physical OEM/TV/TalkBack validation remains incomplete.

### P2 — UI and maintainability

- The redesigned theme branch selected a dark palette unconditionally when the redesign gate was active, despite checking the system theme. This made the approved adaptive light/dark behavior ineffective in the redesigned state.
- `MainActivity.kt` remains a large screen/controller file with multiple responsibilities. A gradual extraction into playback state, library state, player controls and settings components is preferable to a high-risk rewrite.
- The README on main still contains older publication wording; open PR #90 has the corrected v1.1.24 publication facts. Review that PR rather than overwriting it blindly.

### Repository workflow risks

- Open PR #88 duplicates the explicit background-playback feature already present on main after commit `84ea6f4`; do not merge it without reconciling the already-merged code.
- PR #77 (per-item resume/recents/favourites/search/sort) and PR #76 (additional subtitle formats) are old, unmerged branches. Rebase and re-run current CI before considering any part of them.
- Existing `docs/vlc-gap-matrix.md` is dated 16 November and explicitly says its source review was against an older commit. This audit supersedes it for the current base.
- No source branch should be merged or release published until the owner approves the exact PR.

## Changes started on this branch

1. **Adaptive professional theme:** redesigned Netra Player now selects a light palette when Android is in light mode and a dark palette when Android is in dark mode. Existing non-redesign theme behavior remains.
2. **Explicit MP3 / audio-only policy:** the player button now labels the mode as "MP3 Mode (Audio only)" to distinguish it from file conversion. When that per-item mode is enabled, it explicitly permits background audio even if the general background-playback switch is OFF. Ordinary video continues to obey the global Pause/Stop setting.
3. **Headphone preference persistence:** the Virtualizer ON/OFF choice is now stored in app-private preferences and restored when the playback service attaches. The underlying effect remains device-dependent virtual surround, not full HRTF positional audio.
4. **Playback-position checkpoint:** the service now saves the current media ID, display title and position every five seconds while playback is advancing, and saves on state/item transitions. This narrows the recovery window if Android kills the process without a normal service-destroy callback.
5. **Unit tests:** added assertions that explicit audio-only mode overrides global Pause/Stop, while ordinary video continues to obey that policy.

## Required validation before merge

- Run all unit tests and Android emulator/device tests on the exact PR head.
- Add an instrumentation test for the complete audio-only lock-screen cycle, including playback position advancing while screen is off and video returning at the same position when screen is on.
- Test process death and service recreation with a real local video fixture; verify SAF URI permission survives.
- Test wired headset, Bluetooth A2DP, Bluetooth LE headset and headset removal/reconnection on real devices.
- Compare the Virtualizer effect ON/OFF at safe volume levels; verify no clipping, sudden volume jumps or preference reset.
- Confirm notification/lock-screen play, pause, seek, next and previous controls.
- Test calls, audio-focus loss, other media apps, battery saver, Doze, OEM background restrictions and low-memory recovery.
- Test light/dark theme changes while app is running and after activity recreation.
- Add TalkBack, large font, landscape, Android TV/D-pad and narrow-screen checks.
- Verify codec/container claims against actual decoder support. Do not infer codec support from file extensions.
- Review the release APK signature, package identity and SHA-256 before any release.

## Explicit non-goals / truth constraints

- Audio-only mode does not create or export an MP3 file.
- Android Virtualizer is not a custom HRTF or head-tracked 3D renderer.
- Do not claim MX/VLC codec parity without decoder and device evidence.
- Do not copy VLC or MX Player code, assets, names, icons or proprietary UI.
- No broad storage permission, microphone, contacts, location, or unrelated permission should be added for these playback features.
- No merge, production release or APK publication is performed by this audit branch.


## Additional owner requirements — offline, ad-free and eye-rest behavior (8 December 2026)

### Offline / ad-free implementation changes on this branch

- Removed `INTERNET` and `ACCESS_NETWORK_STATE` from the Android manifest. The app no longer declares Android network access.
- Removed the HTTPS App Link and update-route activity entry from the manifest.
- Removed startup update polling and the active-user usage ping call from MainActivity.
- Removed the in-app automatic update prompt from app startup. Updates must be obtained separately by the user through the Netra Ecosystem distribution workflow; the Player app itself does not poll or download.
- Changed the crash-report card to local-only viewing. It no longer offers a network send action.
- Current Gradle dependencies contain no identified advertising SDK. No ad display or ad mediation code was identified in the reviewed app dependency list.
- Network-related legacy classes and test fixtures remain in the repository but are no longer invoked by app startup. With no INTERNET permission, their network requests cannot be opened by the app. They should be removed in a separate cleanup after dependent tests are migrated.
- The app may still display Android's system media notification and use Android's local media/file-picker APIs. Those are not ads and do not require internet access.

### Health Mode recommendation

Adopt the widely used **20-20-20** eye-rest reminder as the default baseline: after 20 minutes of continuous foreground video viewing, pause video and audio for a 20-second break. During the break, show a full-screen dark/black rest overlay with a simple countdown and a short instruction to look at a distant object (about 6 metres / 20 feet) and blink normally. Do not play audio during the break. After 20 seconds, resume the same video position only if playback was active before the break. If the user had paused manually, do not auto-resume.

Important details:
- Count only visible foreground video playback, not audio-only listening, background audio, paused video, or time while another app is foreground.
- Reset the 20-minute counter after the break. Do not count the 20-second rest interval.
- Provide a Health Mode ON/OFF setting, default ON, and an accessible "Take break now" option.
- Do not claim this prevents eye disease or guarantees protection. It is a habit reminder to reduce continuous near-focus time.
- A 20-second black overlay is not the same as physically powering off the display. Android apps cannot reliably force the phone's display power state off as an ordinary media feature; use an in-app black overlay and pause the player.
- Consider a longer walk/stand/stretch break periodically; pediatric guidance also recommends regular breaks, posture changes and outdoor activity.

Evidence: American Academy of Ophthalmology 20-20-20 advice; WHO vision/eye-screening guidance; American Academy of Pediatrics screen-break guidance:
- https://www.aao.org/eye-health/diseases/what-is-eye-strain
- https://iris.who.int/bitstream/handle/10665/375590/9789240082458-eng.pdf
- https://www.healthychildren.org/English/health-issues/conditions/eyes/Pages/What-Too-Much-Screen-Time-Does-to-Your-Childs-Eyes.aspx

**Health Mode implementation now exists on this branch:** a local ON/OFF preference (default ON), a foreground-video-only 20-minute counter, a 20-second black rest overlay, a distant-focus/blink prompt, and a manual Take break now control. Automatic resume occurs only when playback was active at break start; the user can choose Keep playback paused. Unit policy tests have been added but have not yet run in CI. Device/lifecycle/accessibility verification remains outstanding.


## Implementation update — 8 December 2026 (branch head after 3c191bb)

- Added a service-level audio-output guard for per-item MP3/audio-only mode. It selects a connected wired/Bluetooth/USB/BLE headset as Media3's preferred output device and pauses when none is present or the preferred route cannot be applied. Device add/remove callbacks re-evaluate the route; play requests are guarded as well.
- The MP3 Mode control now identifies itself as headphone-only and shows a connection prompt when no headset is detected. Reconnecting does not auto-resume; the user must press Play.
- Added Health Mode UI and timer as described above, plus pure policy tests.
- Important qualification: Android's device-change callback is not a hard real-time hardware mute. A brief routing transition may occur on some OEM/device combinations. No claim of zero speaker leakage is permitted until physical wired and Bluetooth tests verify it.
- Current validation status: no GitHub Actions run was returned for the latest branch head; no build, unit-test, emulator, or physical-device result is claimed.
