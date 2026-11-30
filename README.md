# Netra Player

Android local video and MP3 player by Prayagi Team, part of [Netra Ecosystem](https://prayagi-store-and-services.github.io/netra-eco/).

## Public release: v1.1.24

Current published release: [v1.1.24](https://github.com/prayagi-store-and-services/netra-player/releases/tag/v1.1.24), versionCode 40, published 30 November 2026. The inherited feature list below was originally checked against v1.1.16.8; it is not a new physical-device certification.

- Open a video or MP3 file through Android's file picker, or browse a selected folder with previous/next queue controls.
- Continue the last selected file from its saved position. Playback runs in a Media3 service, with Android media controls and background audio subject to Android limits.
- Choose supported audio/subtitle tracks and open an external `.srt` subtitle file. Unsupported files or tracks show an error or Unavailable; codec support depends on the device.
- Local playback works offline. No login is required. Updates and optional crash reports or usage counts have separate network paths; local playback does not mean the entire app has no network activity.
- Current releases use a metadata-only update notice and hand off to the exact Player page in compatible Netra Ecosystem or on its website. Retired updater jobs are inert; Android controls any installation.

## Published v1.1.23 update handoff (versionCode 39)

The newer source changes updating to a metadata-only notice and an exact Player page handoff in compatible Netra Ecosystem or on its website. Legacy updater jobs are inert in that source. The signed v1.1.23 release was published on 28 November 2026. This documentation correction does not publish another APK.

## Description maintenance

Whenever a feature or architecture changes, update the app/store/site/Eco description, README and release notes against the released source. Keep unreleased work, automated checks and physical-device validation separate. No phone-testing, codec-coverage or performance result is claimed by this description.

## Build

Kotlin, Jetpack Compose and AndroidX Media3 ExoPlayer. CI installs Gradle 9.3.1 with JDK 21 and an Android SDK, then runs `gradle :app:testDebugUnitTest :app:assembleRelease` with the release signing environment. No Gradle wrapper is committed.

Use reviewable PRs and green checks at the exact reviewed head, not direct main pushes. Audit the signed APK's identity, certificate and contents before publication. See SECURITY.md and WHATS_NEW.md for the release and data boundaries.

## Published v1.1.23 scope
On-device media info panel (display name, extension-based container hint, resolver MIME, Media3 track details, last plain-words playback error) and a documented compatibility matrix; lifecycle clock code extracted unchanged into ui/PlayerClock.kt. Panel is local only: no paths, content, telemetry or network. No new permissions, dependency or endpoint. The signed release is published; this section describes its source scope, not physical-device acceptance. Physical-device service/process-death, TV, headset and battery testing are not claimed.

## Published v1.1.24 background policy
An explicit Background playback switch defaults ON to preserve existing behavior. When OFF, choose Pause or Stop when the screen turns off or the app is backgrounded. Exact-main CI passed 119 unit tests and 15 API-35 emulator tests, including actual Pause/background, screen-off Stop and normal Play resume. The published APK identity, production certificate, hash and metadata were checked. Physical headset/OEM behavior, battery drain and performance remain NOT VERIFIED. This does not complete the library, broader subtitle or DSP roadmap.
