# Netra Player

Android local video and MP3 player by Prayagi Team, part of [Netra Ecosystem](https://prayagi-store-and-services.github.io/netra-eco/).

## Public release: v1.1.24

The latest published release is [v1.1.24](https://github.com/prayagi-store-and-services/netra-player/releases/tag/v1.1.24). This description was last verified in detail against [v1.1.16.8](https://github.com/prayagi-store-and-services/netra-player/releases/tag/v1.1.16.8) (versionCode 30); line-by-line re-verification against later releases is pending.

- Open a video or MP3 file through Android's file picker, or browse a selected folder with previous/next queue controls.
- Continue the last selected file from its saved position. Playback runs in a Media3 service, with Android media controls and background audio subject to Android limits.
- Choose supported audio/subtitle tracks and open an external `.srt` subtitle file. Unsupported files or tracks show an error or Unavailable; codec support depends on the device.
- Local playback works offline. No login is required. Updates and optional crash reports or usage counts have separate network paths; local playback does not mean the entire app has no network activity.
- v1.1.16.8 contained the older update check and verified APK background-download path; whether v1.1.18 still does is not re-verified here. Android confirmation is required to install. Do not describe it as Eco-only updating.

## Earlier prepared candidate: v1.1.23 (versionCode 39)

The newer source changes updating to a metadata-only notice and an exact Player page handoff in compatible Netra Ecosystem or on its website. Legacy updater jobs are inert in that source. These changes were prepared for v1.1.23; whether the published v1.1.24 release contains them is not re-verified in this README. This README change does not publish an APK.

## Description maintenance

Whenever a feature or architecture changes, update the app/store/site/Eco description, README and release notes against the released source. Keep unreleased work, automated checks and physical-device validation separate. No phone-testing, codec-coverage or performance result is claimed by this description.

## Build

Kotlin, Jetpack Compose and AndroidX Media3 ExoPlayer. CI installs Gradle 9.3.1 with JDK 21 and an Android SDK, then runs `gradle :app:testDebugUnitTest :app:assembleRelease` with the release signing environment. No Gradle wrapper is committed.

Use reviewable PRs and green checks at the exact reviewed head, not direct main pushes. Audit the signed APK's identity, certificate and contents before publication. See SECURITY.md and WHATS_NEW.md for the release and data boundaries.

## 1.1.23 candidate scope
On-device media info panel (display name, extension-based container hint, resolver MIME, Media3 track details, last plain-words playback error) and a documented compatibility matrix; lifecycle clock code extracted unchanged into ui/PlayerClock.kt. Panel is local only: no paths, content, telemetry or network. No new permissions, dependency or endpoint. Final combined-head CI and signed-candidate inspection are required before publication. Physical-device service/process-death, TV, headset and battery testing are not claimed.
