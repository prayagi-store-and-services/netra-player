## v1.1.23 - media info panel and clock extraction

Feature plus refactor, not a vulnerability fix, and none is claimed. The media info panel shows the display name, a container hint taken from the file extension (labelled as a hint, not sniffed), the resolver MIME, per-track type/codec/selection from Media3, and the last plain-words playback error. Local only: no file paths, no content, no telemetry, no network. The lifecycle clock and update entry activity moved from MainActivity to ui/PlayerClock.kt with unchanged behavior, package and class names. No new permission, dependency, endpoint or stored data. Automated build/test evidence only; not verified on a physical phone.

## v1.1.22 - skip spoken announcements while media plays

Behaviour change, not a vulnerability fix, and no vulnerability fix is claimed. The Jay Mata Di greeting is now skipped whenever other media (video or audio) is playing. It no longer pauses, ducks or takes audio focus. The check runs before starting and again right before speaking; if it cannot decide, the announcement is skipped. Known limits: silent video, cast/remote playback and manufacturer-hidden players may not be detected;. No new permission, library, endpoint or data. Automated build/test evidence only; not verified on a physical phone.

## v1.1.21 - media selection and persisted audio-only mode

Playback and privacy-consent improvements, not a claimed vulnerability patch. Audio/video MIME selection is expanded; missing or generic MIME uses a bounded extension list, not unrestricted file admission. Media3/device decoders still decide playback support. No new permissions, libraries or network endpoints. Audio-only preference keys contain the selected media URI in app-private preferences; backup remains disabled and these preferences are not uploaded. The service and activity respect that choice across queue and lifecycle changes. Stadium Sound remains an Android Virtualizer effect with honest device limitations. The release validation checks the signed APK package and version against source, plus the existing fixed certificate continuity check.

Emulator coverage includes real local playback, audio-only UI toggle, activity recreation, background queue transition, notification controls, subtitles and narrow-screen track dialog. Physical-device battery, thermal, headphone acoustics, Bluetooth/headset interruption and full service/process-death recovery remain NOT VERIFIED. Do not describe this as physical-device certification.

## v1.1.20 - gesture controls

UI change only. Touch gestures adjust the activity window brightness and the music stream volume through standard Android APIs, and seek the local player. No new permission, dependency, network endpoint or stored data; brightness resets to the system default on leaving the player. This is a playback/UI feature, not a vulnerability fix.
## v1.1.19 - picture in picture for video

UI change only. Adds the supportsPictureInPicture activity attribute and a button that asks the system to enter PiP while a video plays. No new permission, dependency, network endpoint or stored data. Media remains on the device; PiP rendering is done by the system. This is a playback/UI feature, not a vulnerability fix.

## v1.1.18 - update notice cadence

Presentation/cadence change only. Update checks remain metadata-only (one small GitHub releases read; artifact fields are never read, nothing downloads). Cadence rises to at most every 6 hours with the same backoff; the settings card hides update status unless a newer version verifies. No new permission, dependency, endpoint or stored data.

## 1.1.16.10 metadata-only notices
Daily battery/network-constrained WorkManager checks share a persisted attempt gate with foreground checks. Notification permission and blocked channels are respected; notices are version-deduplicated. Update taps resolve at tap time, falling back to the exact Eco website page if compatible Eco cannot open. No APK handling or install permission. Adds normal ACCESS_NETWORK_STATE for constrained background work. No new library, telemetry or server. This is not a vulnerability patch or proof of physical-device battery performance. Release requires final-head CI, independent review and native UI inspection.

# Playback controls and track choices (v1.1.16.7)

- Audio and subtitle choices stay pending until Use selected tracks. Cancel leaves playback parameters unchanged. Long track names wrap in a scrollable dialog.
- Fullscreen title and track overlays follow the native controller visibility. Audio titles sit away from the center controls. Existing Fit/Crop/Stretch size modes are preserved.
- No new permission, dependency, network endpoint, data collection or file access. Selected media remains on the device. This is a playback/UI patch, not a vulnerability fix.
- Android emulator tests cover background audio, notification pause/play, real-touch fullscreen show/hide, track apply/cancel, long-label scrolling and video resize modes. Physical-device, Android TV/D-pad and TalkBack testing are not claimed. Earlier controller-state diagnostics remain for regression investigation; their original cause is not claimed as conclusively explained.

# Fuller crash reports (v1.1.16.4)

# Crash report consent: destination shown before Send (v1.1.16.6)

- The Crash report card and the preview dialog now name the destination before anything is sent: developer email prayagideepak@gmail.com through the FormSubmit service (formsubmit.co). The exact report text is still shown first, and sending still happens only when you tap Send. Text-only change; no new permission, library or server. Not a vulnerability fix.

- Automatic crash reports used to be cut off before the root cause when an exception was wrapped in others. The report now keeps a few frames of each wrapper and more frames of the root cause, within a larger size limit (6000 characters).
- Still only class names and code locations, never exception messages. No new permission, library or server. Not a vulnerability fix.

# Verified web link (v1.1.16.3)

- The app now declares a verified web link for its own page, https://prayagi-store-and-services.github.io/netra-eco/app/player. Android opens the link in the app only when the website's assetlinks.json confirms this app's package and signing certificate; otherwise it stays in the browser.
- It is only an entry point: no screen reads data from the link, nothing is stored or sent. No new permission, library or server. Not a vulnerability fix.

# Ecosystem branding (v1.1.16)

- About adds "Netra Ecosystem" immediately after the app version. The header is unchanged.
- Text-only branding: no new permissions, dependencies, endpoints, data collection, media access or background behavior. Not a vulnerability fix.
- Existing playback, subtitle, update and privacy checks remain required.

# Playback size control (v1.1.15)

- Original Netra Fit/Crop/Stretch controls use Media3 resize modes. Fit is default; Crop can hide picture edges and Stretch can distort proportions. User-selected local media only.
- No VLC code/assets, new dependency, permission, endpoint, file access, or stored personal data. This is a playback improvement, not a claimed vulnerability patch.
- Require actual video resize-mode assertions and screenshots before release. No claim of VLC codec parity or hardware decoding coverage.

# Security notes - Netra Player

## User-selected SRT subtitles (v1.1.14)
- The system file picker opens an .srt file chosen by the user. Name extension is checked, and Media3 parses/renders the local subtitle data. No subtitle search/download server.
- Read access is kept through the picker grant, no broad storage permission. Adding subtitles preserves the selected media, queue position and play/pause state. Nothing is uploaded.
- No new library, permission or endpoint. Unsupported or unreadable subtitle content must report the actual playback error.


## Folder list and queue (v1.1.13)
- Android's system folder picker grants read access only to the chosen folder. No broad storage permission. The app queries direct children off the UI thread and lists video/MP3 only; it does not scan other folders.
- Tapping a file starts a queue of that folder's supported files. Previous/Next and automatic advance use Media3's existing playlist. File names and content stay on the device.
- Folder read access is persisted using the picker grant; lost access is reported and the user picks again. No new library, server or app permission.


## Background audio (v1.1.12)
- Playback lives in an Android MediaSessionService. Locking the screen/backgrounding disables the video track while audio keeps playing. Media3 supplies media controls in the notification. Audio focus is respected; unplugging headphones pauses playback.
- New library: androidx.media3:media3-session 1.11.1. New normal permissions: FOREGROUND_SERVICE and FOREGROUND_SERVICE_MEDIA_PLAYBACK. Existing notification permission is explained in Settings.
- The session accepts this app and Android-trusted media controllers, not arbitrary apps. No file content is uploaded and no new remote endpoint is added.
- Service stops/release behaviour follows Media3 when playback is no longer ongoing. Device audio/notification behaviour must be checked separately from compile/unit checks.


## Track choices (v1.1.11)
- Audio and subtitle choices list only supported tracks returned by Media3 for the selected file. Unknown languages are labelled unavailable, never guessed. Automatic selection and subtitles off are available.
- No new permission, dependency, network request or stored data. Media files stay on the phone.
- Release requires green build/tests. Device validation is separate from build checks; no device crash-free percentage is claimed.


## Downloads fix and download list (v1.1.10)
- Download progress now counts up (percent downloaded) and the time left no longer rises. A finished update file stays in a Downloads list with Install and Delete, and is deleted automatically once that version is installed. Partial or unknown files are cleaned.
- Files stay in the app's private cache folder only. No new permission, library or network call.

## Update alert (v1.1.9)
- Every 6 hours (network needed) the app checks its own public GitHub release and, when a newer version exists, shows one notification. Tapping it downloads the build, checks size and SHA-256, and opens the Android installer. The notification is silent.
- New permission: POST_NOTIFICATIONS (asked once on Android 13+; if refused, no notification is shown). New library: AndroidX WorkManager work-runtime-ktx 2.10.0. No new server, no personal data.

## Clearer playback errors (v1.1.8)
- When a file cannot be played, the message now says the real reason Android reports: file not found, permission lost, format not supported by this phone, damaged file, or too demanding for the phone. Other errors keep the old generic message. Nothing is guessed.
- No new permission, library or network call. The message is shown on screen only; nothing is sent anywhere.

Netra Player is only a video and music player. It plays files that you choose on your phone. Files are opened through the Android file picker and are never uploaded.

## Standard header (v1.1.1)
The header is the Netra standard: 56 dp, fixed, only the app name, the installed version and the live date and time. Everything else scrolls; only this header and the bottom bar stay fixed. No new permission, network call or library. Every shown value needs a real evidence source, otherwise "Unavailable".

## Current candidate network paths (v1.1.21)
- GitHub version metadata only: `https://github.com/prayagi-store-and-services/netra-player/releases/latest/download/latest.json`. Player does not read APK artifact fields or download/install APKs. Update opens the exact Player Eco page.
- Firestore REST (Netra project netra-ai-jan): optional daily/monthly +1 count. Disabled until explicit informed opt-in in About. The legacy default-on key is not migrated as consent. No media, file names, device/account ID or location in the request body. The service receives the network request, including its source IP in transit.
- FormSubmit crash reports require preview and an explicit Send tap. Developer email and service destination are shown first. No automatic report upload.
- Public Eco catalogue/roadmap and app metadata reads remain network paths. These statements do not claim hosting services lack network logs.

Older version sections above describe historical behavior, not current APK downloads or default-on consent.

## Permissions
- INTERNET: update check and the usage count.
- REQUEST_INSTALL_PACKAGES: installing an update you tapped.

## Version in the header and "What's new" (v1.1.0)
- The header now shows the installed version (read from Android's package info; "Unavailable" if Android does not return it). When "Check for update" finds a newer version, the release notes written for that version are shown before you tap Update. Notes come only from the release file in this repository's own releases; if there are none, nothing is shown. No new permission, no new network call, no new library.
- Rule for all Netra apps: every datum shown must be backed by real evidence; when none is available the app shows "Unavailable" and nothing is made up.

## Android TV (v1.0.1)
- The app also installs on Android TV (leanback launcher, no touchscreen needed). This adds no permission. It is built and unit-tested in CI but not yet tried on a real TV by us.

## Update safety
- The updater only accepts releases from the prayagi-store-and-services organization, a valid vX.Y.Z tag and a 64-character sha256, and checks the downloaded size.
- Installer files are deleted after the update is installed or cancelled.

## Dependencies
- AndroidX Media3 (exoplayer, ui) 1.11.1.

No keys or tokens are stored in the app. Report problems through the Netra website contact form.

## Crash report (version 1.1.2)

- If the app crashes, a short report is saved on the device. Nothing is sent by itself. The "Crash report" card has a "Send crash report" button: it first shows the exact text (app, app version, phone model, Android version, the crash trace with class names and code locations only, no exception messages) and sends only if you tap Send; "Share instead" lets you pick any app. If no crash is saved it says Unavailable. A send counts as done only when the forwarding service (formsubmit.co) confirms it. No name, email, location, files or device ID is included.

## Video and MP3 only (version 1.1.3)

- The file picker now offers video files and MP3 files only (before, it offered every audio type). A file that is picked from elsewhere is checked by its type, with the .mp3 name used when the phone gives no type, and anything else is refused with a message.
- No new permission, network call or library. Files are still opened through Android's own picker and never uploaded.

## Home screen widget and "Continue" (version 1.1.4)

- New home screen widget "Netra Player - Continue": shows the last video or MP3 you played and where it stopped, with the time it was saved. If nothing was played yet it shows "Unavailable". The widget has no timer and no background work: the app asks it to redraw only when a new position is saved (when you pick a file and when the app leaves the screen).
- New local storage (this phone only, not backed up because backup is off): the address Android gave for the file, its name, the stop position and the save time. Nothing is sent anywhere.
- The file picker now keeps read access to the file you picked (Android's "persistable" permission, requested through the same picker, no new app permission), so the "Continue" button can reopen it. If Android no longer allows it, the app says so and asks you to pick the file again.
- No new app permission, network call or library.

## Permissions list (version 1.1.5)

- New "Permissions" card on the Update screen: lists each permission the app uses (Internet, Install apps), the plain reason, and the live status read from Android when you open the screen (no timer). Tapping "Install apps" opens the Android page where you can allow or stop it. Internet is a normal permission that cannot be switched off from there, so it is shown as always allowed.
- No new permission, network call or library.

## Festival banner (version 1.1.6)

- A card at the top of the app shows today's festival (India calendar, bundled in the app, from timeanddate.com India 2026-2027) or "coming soon" for a festival within 3 days, with the live date and time. India's Independence Day (15 August) is shown too. It has no death anniversaries and no other country's days. After 2027 there is no data, so no banner is shown and nothing is invented. A date marked "may differ by a day" says so.
- It works offline. No new permission, network call or library.

## Real video player screen (version 1.1.7)
- With no file chosen, the big empty black box is gone. You see one clear "Open video or MP3 file" button and, if you played something before, a "Continue" button with the real saved position.
- Once a file is open, the video shows at 16:9 with the standard Media3 controls: play and pause, a seek bar, current time and total length, back and forward jump buttons, and a full-screen button. The controls hide after 4 seconds and come back on a tap.
- Full screen hides the header, footer and banner, turns the phone to landscape and hides the system bars (swipe to see them). Back or the full-screen button leaves full screen. Playback continues through the turn.
- An MP3 shows "Audio" and the file name in the player area. A file with no video track is detected from the file itself, not guessed.
- No new permission, library or network call. The activity now handles screen turns itself (configChanges) so playback is not restarted when the phone turns.

## Version 1.1.12.1
- The local calendar state is refreshed when the activity resumes. No server flag, device identifier, new app permission or background alarm is used for that state.
- The About screen distinguishes offline media playback from network-based updates, optional usage counts and manually submitted crash reports.
- The existing roadmap URL is read only when its About card is shown. Requests contain no local media, file URI, account or device identifier. Network services still receive ordinary connection metadata.
- Crash reports remain manual, preview-first, with sanitized class/code-location traces and the disclosed phone model/app/Android versions. No broader security-fix claim is made for this patch.
## Update input hardening (version 1.1.12)
- Notification-triggered downloads use a non-exported activity reached by the app's immutable PendingIntent. The exported launcher ignores update extras from other apps.
- Update metadata is limited to 1 MiB while reading, not after allocating the complete response. Three-part and four-part numeric release tags are accepted; path separators and extra components are refused.
- Shared Firestore rules, server rate limits and FormSubmit controls require separate server evidence. Local once-per-day counter preferences are not a server security control.
- Dependency vulnerability alerts were inactive at audit time. No claim of zero vulnerable dependencies is made from that state.

## Explicit HTTPS-only transport policy
- The manifest explicitly refuses cleartext traffic and loads a network security configuration with system certificate authorities only. User-installed certificate authorities and debug trust overrides are not included.
- This app policy applies independently of whether a VPN is enabled. It does not encrypt other apps' traffic or provide a device-wide VPN.
- Device tests assert global and per-host cleartext refusal and the packaged trust-anchor configuration. Existing HTTPS endpoints retain normal certificate/hostname validation. No ADB command is required for normal app use; emulator setup commands are development-only.

2026-10-18 crash-report facts (1.1.16.2): crash reports now stamp the app version and crash time at the moment of the crash, from the compile-time version constant (a PackageManager lookup can fail mid-crash and was the one path that could save version "unknown"; an old crash viewed after an update also no longer borrows the newer app's version label). BuildConfig generation is enabled for this. Reports saved by older versions keep the honest "unknown (crash was saved by an older app version)" label. Reports still contain only app name, version, crash time, phone model, Android version and the sanitized trace; no new data, permission or network change. Player repo change explicitly approved by Deepak for this item (18 Oct 9:41 PM).

2026-10-23 crash-consent restore (1.1.16.5): crash reports are no longer sent automatically. A crash is still saved on the device with the same fields (app name, version, crash time, phone model, Android version, sanitized trace); the existing Crash report card shows exactly what will be sent and where before the user taps Send, and nothing leaves the phone without that explicit action. Removes the only automatic upload; no new data, permission or network change; existing saved reports untouched, nothing deleted. Restores the 7 Oct opt-in rule (server sends only after the user sees the data and agrees). CI verified; physical phone confirmation pending.

## 1 November 2026
Player 1.1.17 adds a headphone 3D stadium sound effect (Android Virtualizer on the playback audio session). New manifest permission: MODIFY_AUDIO_SETTINGS, a normal (non-runtime) permission required for audio effects; it is used only to create and toggle the effect on this app's own audio session. Headphone detection reads the system's current output device list only; nothing is recorded, stored or sent. The effect is user-controlled, default off, and auto-disables when headphones disconnect. Device support is probed at runtime and unsupported phones show an honest Unavailable note.

## 27 October 2026
Player reads capped version metadata only; APK download/install and update-only provider are removed. Compatible Eco or the exact Player website page handles updates. This is not a Play policy or warning guarantee.
