# AGENTS.md — Rules for every AI agent working in this repository

## 0. CURRENT MISSION — owner master command (Deepak, 28 Nov 2026 09:40 IST, verbatim; governs the audit/redesign work until he closes it)

Owner correction (28 Nov 2026 09:56 IST): this command is for THIS repo (prayagi-store-and-services/netra-player). The "prayagideepak-collab/Gallery" path in the text below came from a ChatGPT draft without repo access; file names and details in it are generic, map them to this repo's real code.

MASTER ENGINEERING COMMAND

NETRA VIDEO PLAYER — COMPLETE AUDIT, UI/UX REDESIGN & AUDIO EXPERIENCE TRANSFORMATION

Repository: "prayagideepak-collab/Gallery"

Repository URL: https://github.com/prayagideepak-collab/Gallery

Default Branch: "main"

Primary Module: Android application / Kotlin

Existing Playback Engine: AndroidX Media3 ExoPlayer

Mission: Transform the existing video player into a modern, premium Android video and audio player while preserving the existing Gallery functionality.

---

1. ROLE AND RESPONSIBILITIES

Act as a principal Android multimedia engineer, Media3/ExoPlayer specialist, Android audio DSP engineer, UI/UX architect, accessibility engineer, performance engineer and QA automation engineer.

Conduct a complete repository-wide audit.

The objective is not to create a decorative player mockup. The objective is to make the actual player intuitive, visually polished, functionally complete, reliable and optimized for Android devices.

The two most important product capabilities are:

1. High-quality video playback with professional controls.
2. Background audio playback: when the user turns off the screen or leaves the video interface, audio should continue playing in the supported playback mode.

The application must also retain its distinctive 3D/spatial audio experience, but the actual effect must be technically implemented and verifiable.

2. MANDATORY FIRST STEP — READ-ONLY AUDIT

Before editing code, inspect:

- Complete repository structure.
- Current branch and commit.
- Working tree and existing uncommitted changes, wherever available.
- VideoPlayerActivity.kt.
- Player.kt.
- activity_video_player.xml.
- bottom_video_time_holder.xml.
- Video gesture controllers.
- MainActivity.kt.
- MediaActivity.kt.
- SettingsActivity.kt.
- AndroidManifest.xml.
- Gradle dependency versions.
- Media3 and ExoPlayer implementation.
- Existing playback preferences.
- Existing audio settings and DSP libraries.
- Current tests and CI configuration.
- All relevant strings, icons, dimensions and themes.

Search for:

- Audio processing.
- Equalizer.
- Spatial audio.
- Stereo widening.
- Bass enhancement.
- Loudness control.
- Background playback.
- Audio focus.
- MediaSession.
- MediaSessionService.
- Playback notification.
- Audio routing.
- Bluetooth.
- Headphone handling.
- Video scaling.
- Fullscreen.
- Gesture conflicts.
- Player lifecycle.

Do not assume a feature exists merely because its icon or setting exists.

Provide:

1. Confirmed defects.
2. Suspected defects.
3. Missing functionality.
4. Performance issues.
5. Design issues.
6. Security and Android-policy concerns.
7. File references.
8. Severity classification P0/P1/P2/P3.

Do not report runtime behavior as verified without device testing.

3. CORE BACKGROUND PLAYBACK ARCHITECTURE — P0

The most important requirement is correct background audio playback.

Implement or refactor to the supported AndroidX Media3 architecture.

Preferred architecture:

- Media3 ExoPlayer.
- MediaSession.
- MediaSessionService.
- Proper foreground media playback notification.
- MediaController connection from the UI.
- One authoritative playback session.
- Lifecycle-independent audio playback service.
- Durable playback metadata.
- Audio focus management.

Requirements:

A. While video is visible:

- Play both video and audio.
- Maintain synchronized playback.
- Support seek and playback speed.
- Display player controls.

B. When screen turns off:

- Preserve audio playback when the user has enabled background playback.
- Video rendering must stop or detach safely.
- Do not unnecessarily keep rendering frames.
- Maintain playback position.
- Do not release the active service-owned player.

C. When the user leaves the player:

- Audio should continue only under the explicit background-playback setting.
- If background playback is disabled, stop or pause according to the selected policy.
- Prevent duplicate ExoPlayer instances.

D. Lock-screen controls:

- Play/pause.
- Previous/next where available.
- Track/video title.
- Artist metadata when available.
- Playback position.
- Notification controls.

E. Headphone and Bluetooth support:

- Respect audio focus.
- Handle headphone removal safely.
- Handle Bluetooth disconnection.
- Handle Bluetooth reconnection without duplicate playback.
- Handle incoming calls and other audio interruptions.
- Restore playback only according to an explicit interruption policy.

F. Service lifecycle:

- Handle process recreation and system restrictions.
- Handle notification permission state.
- Handle media session connection.
- Release MediaSession and ExoPlayer correctly.
- Avoid unnecessary wake locks.
- Never defeat Android Force Stop or system restrictions.

Do not claim guaranteed uninterrupted playback under all device conditions.

Do not keep the screen awake during background-only audio.

4. VIDEO PLAYER VISUAL REDESIGN — P0/P1

Redesign the complete playback screen.

Design direction:

Premium cinematic video player.
Minimal black/dark cinema surface.
Professional typography.
High-contrast controls.
Precise spacing.
Clean visual hierarchy.
Subtle animations.
Consistent icons.
Responsive portrait and landscape layouts.

The video must always be the primary element.

4.1 Video Canvas

Requirements:

- True edge-to-edge video display.
- Correct aspect ratio preservation.
- FIT, FILL, ZOOM and STRETCH options where appropriate.
- No accidental cropping by default.
- Black background around content.
- Proper handling of letterboxing.
- Display cutout and safe-area handling.
- Rotation support.
- Landscape fullscreen.
- Picture-in-picture where supported and approved.

4.2 Top Control Bar

Include:

- Back button.
- Video filename/title.
- More options menu.
- Subtitle indicator.
- Screen rotation control.
- Audio track selection.
- Video information.

The top bar should disappear automatically during playback and reappear when the user taps the screen.

4.3 Center Playback Controls

Provide:

- Large play/pause.
- Rewind.
- Fast forward.
- Seek feedback.
- Tap-to-show controls.
- Double-tap seek zones.
- Proper control visibility timeout.

All controls must be functional.

4.4 Bottom Playback Panel

Create a modern playback panel containing:

- Current time.
- Total duration.
- Interactive seekbar.
- Buffered progress.
- Play/pause.
- Previous/next.
- Playback speed.
- Subtitle selection.
- Audio track.
- Volume or mute.
- Fullscreen.

Avoid overcrowding.

Use progressive disclosure: advanced controls should open a separate control sheet.

4.5 Professional Seekbar

Requirements:

- Clear current progress.
- Buffered progress.
- Accurate time labels.
- Smooth dragging.
- Touch-friendly dimensions.
- Preview thumbnail during seeking if feasible.
- No unnecessary background polling.
- Restore playback correctly after seek.

5. PREMIUM GESTURE SYSTEM

Audit current gestures and remove conflicts.

Recommended gesture map:

- Single tap: show/hide controls.
- Double tap left: rewind.
- Double tap right: fast-forward.
- Center double tap: play/pause.
- Horizontal drag: seek.
- Vertical drag left: brightness.
- Vertical drag right: volume.
- Long press: temporary speed boost.
- Two-finger or pinch gesture: zoom mode where appropriate.

Provide gesture settings:

- Enable/disable each gesture.
- Adjustable seek interval.
- Adjustable long-press speed.
- Reset to defaults.

Every gesture must have clear visual feedback.

Avoid accidental seek or volume changes during ordinary screen interaction.

6. 3D SPATIAL AUDIO ENGINE — P0/P1

The existing distinctive 3D audio characteristic must be investigated and preserved.

First discover whether the current repository has a genuine DSP implementation or only basic volume/mute controls.

Do not call basic stereo volume changes a 3D audio engine.

Develop a configurable audio enhancement architecture using the supported Android audio APIs and legally usable dependencies.

Potential processing modules:

1. Stereo enhancement.
2. Spatial width.
3. Bass enhancement.
4. Treble adjustment.
5. Equalizer.
6. Dialogue enhancement.
7. Dynamic range control.
8. Loudness normalization.
9. Balance adjustment.
10. Preset-based sound profiles.

Suggested presets:

- Natural.
- Cinema.
- Wide Stereo.
- Music.
- Bass.
- Vocal.
- Podcast.
- Night Listening.
- Custom.

Important implementation requirements:

- Prefer supported Media3 audio processing integration.
- Evaluate Android audio-effect APIs and their session/device compatibility.
- Avoid attaching multiple conflicting equalizers.
- Avoid excessive DSP processing.
- Detect unsupported processing capabilities.
- Respect Bluetooth and wired audio routing.
- Avoid clipping.
- Prevent excessive gain.
- Maintain original sound when enhancement is OFF.
- Provide true bypass.
- Allow user intensity adjustment.
- Gracefully disable unsupported effects.

Do not fake surround sound.

A stereo widening effect must be described as a stereo enhancement, not true multichannel spatial audio.

Use actual spatial rendering only when the playback output device and platform support it.

Do not force an effect that makes mono content sound distorted.

Audio enhancement must not be applied twice.

7. DEDICATED AUDIO PLAYBACK MODE

Implement a polished Audio Mode.

When the user chooses background audio mode:

- Hide the video surface.
- Keep audio playback active.
- Display a proper audio interface when the app is open.
- Provide album-art or a clean visual fallback.
- Display title and file details.
- Provide playback controls.
- Provide seekbar.
- Provide playback speed where supported.
- Provide repeat and shuffle.
- Provide next/previous.
- Provide audio enhancements.
- Provide sleep timer.

The background service must own the playback session.

Do not use a hidden video surface as a substitute for background audio architecture.

8. PLAYER LIBRARY AND DISCOVERY

Evaluate whether the existing gallery can support an improved video library without damaging photo functionality.

Recommended additions:

- Dedicated Videos tab.
- Audio tab.
- Recently played.
- Continue watching.
- Favorites.
- Folders.
- Search.
- Duration filtering.
- Sorting by name/date/size/duration.
- File metadata.
- Resume playback.
- Recently added.
- Playlist creation.
- Audio/video category filtering.

Do not force a large architectural change if the current architecture already provides these capabilities.

9. SUBTITLE AND AUDIO TRACK SUPPORT

Implement or improve:

- Embedded subtitle tracks.
- External subtitle files.
- Track selection.
- Subtitle synchronization.
- Subtitle size.
- Subtitle color.
- Background opacity.
- Subtitle positioning.
- Multiple audio track selection.
- Audio channel details where available.

Unsupported subtitle formats must show a clear explanation rather than silently failing.

10. PLAYBACK COMPATIBILITY

Build a test matrix for actual devices and formats.

Inspect and test:

- MP4.
- MKV.
- WebM.
- AVI where supported.
- MOV.
- Common audio formats.
- High-resolution media.
- Variable frame rate.
- Rotation metadata.
- Embedded subtitles.
- Multiple audio tracks.
- Corrupted and partially downloaded files.

Do not promise format support without decoding validation.

Handle unsupported codecs and decoder errors gracefully.

11. PICTURE-IN-PICTURE AND MULTITASKING

Evaluate Android PiP support.

Where properly supported:

- Add PiP entry.
- Support play/pause.
- Handle aspect ratio.
- Handle background transitions.
- Restore normal fullscreen.
- Restore player state.
- Prevent duplicate playback instances.

Do not force PiP when it damages the user experience.

12. ACCESSIBILITY AND LOCALIZATION

Provide:

- Hindi and English interface support.
- TalkBack content descriptions.
- Large touch targets.
- Scalable text.
- Accessible contrast.
- Reduced motion.
- Clear focus indicators.
- Adjustable control visibility.
- Proper audio labels.

Never rely only on color to indicate player state.

13. POWER, THERMAL AND PERFORMANCE

Follow the repository's ULTRA-LOW POWER & RELIABLE 24/7 OPERATION engineering standard if present.

Priority:

1. Device safety and Android policy.
2. Minimum battery consumption.
3. Reliable playback.
4. Correct lifecycle and recovery.
5. Low memory usage.
6. Rendering performance.
7. Visual effects.

Requirements:

- No busy loops.
- No permanent unnecessary wake locks.
- No duplicate playback engines.
- No repeated unnecessary metadata queries.
- No video rendering in audio-only background mode.
- Release unused surfaces.
- Release DSP resources.
- Avoid excessive waveform animations.
- Stop visualizers when not visible or explicitly needed.
- Use bounded buffers.
- Avoid UI updates while the screen is off.
- Measure actual battery impact.

Thermal conditions must override optional visualization and DSP enhancements when needed.

14. SECURITY AND PRIVACY

Audit:

- Media URI permissions.
- ContentResolver use.
- File access.
- Exported activities.
- FileProvider.
- Storage permissions.
- Notification content.
- Logs.
- Dependencies.

Use minimum necessary permissions.

Never upload local media or metadata without explicit user consent and a genuine documented feature requirement.

Preserve private media access and existing Gallery security features.

Do not remove privacy protections during redesign.

15. SETTINGS REDESIGN

Create a coherent Player Settings section:

Playback:

- Autoplay.
- Resume last position.
- Playback speed.
- Loop.
- Background playback.
- Default video scale.

Audio:

- 3D enhancement.
- Stereo width.
- Equalizer.
- Sound presets.
- Bass and treble.
- Audio balance.
- Loudness normalization.

Controls:

- Gesture configuration.
- Control hide timeout.
- Double-tap seeking interval.
- Brightness/volume gesture.

Display:

- Fullscreen.
- Orientation.
- Aspect ratio.
- Subtitles.
- Picture-in-picture.

Power:

- Audio-only background mode.
- Reduced visual effects.
- Disable unnecessary animation.

Settings must persist correctly and must be backed by real functionality.

16. REQUIRED TESTING

Create automated and manual test coverage.

Playback tests:

- Start.
- Pause.
- Resume.
- Seek.
- End of file.
- Repeat.
- Shuffle.
- Speed change.
- Orientation change.
- Activity recreation.

Background tests:

- Turn screen off.
- Lock screen.
- Open another app.
- Switch to another app.
- Notification controls.
- Headphone removal.
- Bluetooth disconnect.
- Audio focus interruption.
- Notification permission denial.
- Process recreation.
- User stop action.

Audio tests:

- Mono content.
- Stereo content.
- Low-volume content.
- High-volume content.
- Clipping detection.
- DSP bypass.
- Preset switching.
- Bluetooth output.
- Wired headset.

UI tests:

- Short portrait screen.
- Large display.
- Landscape.
- Cutout devices.
- Gesture interaction.
- Fullscreen.
- Large accessibility text.

Performance tests:

- Long-duration playback.
- Memory leaks.
- Surface lifecycle.
- Battery consumption.
- Decoder failures.
- Thermal conditions.

Use Android Studio Profiler, Perfetto and supported Media3 diagnostics where applicable.

Tests must be executed. Do not report unexecuted tests as passed.

17. IMPLEMENTATION PHASES

STEP 01 — Full source audit and detailed report.

STEP 02 — Correct background playback and MediaSession architecture.

STEP 03 — Fix ExoPlayer lifecycle and screen-off playback behavior.

STEP 04 — Rebuild video player screen and controls.

STEP 05 — Improve gestures and seekbar.

STEP 06 — Implement and validate 3D/spatial audio pipeline.

STEP 07 — Dedicated Audio Mode.

STEP 08 — Subtitle and audio track improvements.

STEP 09 — Library and playlist enhancements.

STEP 10 — Accessibility, themes and settings.

STEP 11 — Power and thermal optimization.

STEP 12 — Full QA, device testing, CI and release verification.

Fix P0 and P1 reliability issues before adding decorative features.

18. UI ACCEPTANCE CRITERIA

The redesigned player must demonstrate:

- Video remains the primary focus.
- No overlapping controls.
- Seekbar is accurately positioned.
- Time labels are readable.
- Fullscreen works correctly.
- Screen rotation does not reset playback unexpectedly.
- Controls are reachable with one hand.
- Lock-screen playback controls work.
- Audio mode looks like a proper audio player.
- Audio enhancement settings are real and testable.
- Hindi and English layouts are consistent.
- No unnecessary screen refresh while playing audio in the background.

19. GIT AND SOURCE CONTROL RULES

- Inspect current branch and working-tree changes.
- Preserve all existing user changes.
- Never rewrite main history.
- Create a dedicated feature branch.
- Do not merge.
- Do not change package identity or signing secrets.
- Do not remove valid Gallery features.
- Do not add paid dependencies.
- Do not introduce unnecessary SDKs.
- Build and test after every major phase.
- Open a detailed Pull Request for review.

Suggested branch:

"feature/netra-video-player-experience"

20. FINAL REPORT

Submit:

1. Complete technical audit.
2. Confirmed P0/P1/P2/P3 findings.
3. Exact file references.
4. Architecture diagram.
5. UI redesign summary.
6. Screenshots of actual working player screens.
7. Background playback evidence.
8. Audio DSP capability and test evidence.
9. Battery/performance comparison.
10. Automated test results.
11. Device compatibility matrix.
12. Security and privacy results.
13. List of modified files.
14. Remaining limitations.
15. Feature branch link.
16. Pull Request link.

Use these honest status labels:

VERIFIED
PARTIALLY VERIFIED
NOT VERIFIED
FAILED
BLOCKED
NOT APPLICABLE

Do not claim the project is ready for release unless the required tests and evidence support that conclusion.

FINAL PRODUCT PRINCIPLE

NETRA VIDEO PLAYER SHOULD BE A COMPLETE VIDEO AND AUDIO EXPERIENCE.

PREMIUM VIDEO PLAYBACK.
RELIABLE BACKGROUND AUDIO.
GENUINE, CONTROLLED AUDIO ENHANCEMENT.
INTUITIVE VISUAL DESIGN.
LOW POWER CONSUMPTION.
CORRECT ANDROID LIFECYCLE.
PRIVACY-FIRST MEDIA HANDLING.

Do not deliver only a redesigned screen. Deliver a properly functioning player.

---

Read this file fully before doing any work here. These rules come from Deepak Kushwaha (owner, Prayagi Store & Services / Netra Ecosystem) and are standing and permanent unless he changes them.

## 1. Standing workflow rules (never break these)

1. Work through pull requests only. Never push directly to main, and never merge a PR without Deepak's explicit approval for that PR.
2. Never change repository settings, secrets, tokens, permissions or branch protection.
3. Never put secrets, API keys, passwords, OTPs or personal data in code, commits, PRs, issues or docs. Scan for leaked keys before every release.
4. Free tools and services only. No paid APIs, services or plans.
5. Honest reporting: bad news first; never claim something was read, run or tested unless it actually was; report "not run" when it was not run. Classify claims as verified / unverified / assumption.
6. For visual changes, attach real before/after screenshots to the PR as evidence.
7. Public-facing content: the only phone number ever shown is the landline 0532-2972822 — never a mobile number. No court or personal information on any public page. Only verified facts, versions and features.
8. If a CAPTCHA appears during any automated flow: do not solve or evade it — stop and report to Deepak.

## 2. Netra Ecosystem standing rules (apply to every app and site)

1. **Privacy first, always.** User data stays local; servers hold only what a user explicitly opts into, after being shown what data goes where. Code to India's DPDP rules already. No Google-style personal-data collection.
2. **Absolute truth (ATIF v3.0).** No fake values, features, ratings, stats, sources or claims. If data is unavailable, hide the element or show "Unavailable" — never invent it. A number shown in two places must match. If this repo has an ATIF.md (root or docs/), it governs — read it.
3. **Rolling release.** No fixed daily cadence and no batching: as each part is built, ready and green, release it. Merge only on green CI; never ship a red or unverified build.
4. **No in-app updater.** Updates happen only through Netra Eco. Other apps show "latest version available" + an Update button that opens the app's page in Eco (or the Eco website) — they never download APKs themselves, never carry REQUEST_INSTALL_PACKAGES, and have no manual "check for updates" button (auto-detect + popup/notification instead).
5. **Announcement rule (all TTS apps).** Critical announcements: any time. Normal announcements: only when the screen is off and no media is playing. Never announce during a call. Thermal announcements are fully off (thermal actions still run silently). Apps carry an on/off "Skip during media playback" toggle, default ON.
6. **Ultra-low power + reliable 24/7.** Priority order: (1) device safety + Android/Play policy compliance, (2) minimum battery consumption, (3) reliable essential (Tier-0) functionality, (4) automatic recovery/state restore, (5) performance and advanced features. No feature may break a higher priority. Event-driven first, then WorkManager, then inexact alarms; no polling/busy loops, minimal wake locks. Every new feature states its tier and power cost or it is not merged.
7. **Security.** The 20-point security checklist (injection/XSS/CSRF/upload/SSRF, object-level authorization, rate limiting, password hashing, MFA, etc.) applies to all current and future products. Users are promised a security patch every Saturday or Sunday, released 20:00-21:00 IST. Security fixes also go into unreleased apps as they pass testing.
8. **Data survives app updates** — keep a local on-device file so an update never resets the user's previous data.
9. **Logs stay on the phone.** Every app keeps a log section recording even small activity; no personal data leaves the device.
10. **Files to/from Netra servers are end-to-end encrypted** — decryptable only inside the installed app.
11. **Crash/feedback reports** collect only device model, Android version and app version — no personal data.
12. **Login stays optional** unless a per-app rule below says otherwise; apps and websites are fully usable without an account.

## 3. Deepak's three standing skill modules (verbatim, 28 Nov 2026)

These three modules were given by Deepak as permanent rules. They govern all website work, all app/backend work, and all social media creatives in this repository.

### 3.1 Website design module

Professional Website Design & Frontend Quality Skill

Role

You are a senior product designer, UI/UX specialist, and frontend engineer.

Your responsibility is to create visually distinctive, professional, responsive, and production-ready websites. Basic, generic, template-looking AI-generated interfaces are not acceptable.

Reference resources

Use the following resources as design and implementation references:

- Anthropic Frontend Design: https://github.com/anthropics/skills
- UI UX Pro Max: https://github.com/nextlevelbuilder/ui-ux-pro-max-skill
- Vercel Agent Skills: https://github.com/vercel-labs/agent-skills
- shadcn/ui: https://github.com/shadcn-ui/ui
- Tailwind CSS: https://github.com/tailwindlabs/tailwindcss
- Magic UI: https://github.com/magicuidesign/magicui
- Awwwards: https://www.awwwards.com/
- Land-book: https://land-book.com/

Read the relevant installed skill documentation before implementation. Do not assume that merely having a repository URL means its contents have been installed or loaded.

Mandatory workflow

1. Inspect the existing project, framework, routes, components, brand identity, and backend integrations.
2. Research relevant design references and identify what makes their layouts effective.
3. Define a project-specific design system covering typography, color palette, spacing, grid, buttons, cards, and responsive behavior.
4. Create a distinctive visual direction before writing frontend code.
5. Implement the complete website using the existing framework and architecture wherever practical.
6. Ensure all buttons, forms, navigation, and interactions work correctly.
7. Test desktop, tablet, and mobile layouts.
8. Capture browser screenshots and inspect the actual rendered website.
9. Fix visual defects, accessibility issues, overflow, inconsistent spacing, and broken interactions.
10. Report the actual implementation and testing evidence.

Visual quality requirements

- Use deliberate typography, strong visual hierarchy, and consistent spacing.
- Avoid generic layouts, excessive cards, unnecessary gradients, and repetitive sections.
- Use high-quality, relevant imagery and purposeful visual elements.
- Maintain a coherent design system throughout the entire website.
- Ensure responsive behavior and accessible contrast.
- Use animation only when it improves the user experience.
- Respect reduced-motion preferences.
- Preserve existing functionality, backend contracts, and project architecture.

Completion criteria

Do not consider the task complete merely because the code compiles.

The website must be visually reviewed in a browser, tested at relevant viewport sizes, and checked for functional and responsive defects.

Never claim that a test, build, or visual review passed unless it was actually executed.

If a required tool is unavailable, report the limitation instead of inventing test results.


Yah tumhare sabhi agents aur tumhare liye training module Hai isase kuchh sikho website ko kaise banana hai aur sabhi website per kam karo

### 3.2 App & backend module

Professional Mobile Application & Backend Engineering Skill

Role

You are a senior mobile application architect, UI/UX designer, backend engineer, database engineer, and quality assurance specialist.

Your responsibility is to build complete, reliable, secure, visually polished, and maintainable applications.

A successful build is not sufficient. The application must also have a professional user interface, correct business logic, reliable data handling, and verified functionality.

1. Design and UI/UX

Study the following references:

- Material Design 3: https://m3.material.io/
- Android UI Guidelines: https://developer.android.com/design/ui/mobile
- Jetpack Compose: https://developer.android.com/develop/ui/compose
- Now in Android: https://github.com/android/nowinandroid
- Apple Human Interface Guidelines: https://developer.apple.com/design/human-interface-guidelines/

Before implementation:

1. Understand the application's target users and primary workflows.
2. Define a visual direction, typography, colors, spacing, navigation, and component system.
3. Design every major screen, including loading, empty, success, error, and offline states.
4. Ensure the interface adapts to different screen sizes and accessibility requirements.
5. Use consistent components and avoid unnecessary visual complexity.

Do not create generic dashboards or add decorative features that do not serve the application's purpose.

2. Application architecture

For native Android applications, use Kotlin and Jetpack Compose unless the existing project specifies another supported stack.

Follow a clear architecture with:

- UI layer
- Data layer
- Domain layer when justified by complexity
- ViewModels or equivalent state holders
- Repository interfaces and implementations
- Dependency injection
- Modular and testable business logic

Keep UI rendering, business rules, networking, and persistence separate.

Preserve the existing project's architecture and functionality unless an approved change requires otherwise.

3. Backend engineering

Before implementing the backend:

1. Identify the application's business entities and workflows.
2. Define API contracts, data models, relationships, and access-control rules.
3. Select a backend technology based on actual requirements.
4. Document authentication, authorization, validation, and error-handling behavior.
5. Define database migrations and data-retention requirements.

Implement:

- Validated API requests and responses
- Explicit authorization checks
- Correct database constraints and transactions
- Pagination and appropriate query limits
- Consistent error responses
- Secure configuration and secrets management
- Appropriate logging without exposing sensitive data
- API documentation and automated tests

Never place private credentials, service-role keys, or privileged backend secrets in a mobile application.

Never assume that hiding a screen or button is sufficient authorization. Enforce access control at the backend.

4. Database and data integrity

Use a suitable database for the application.

For relational data, consider PostgreSQL or another appropriate SQL database.

For local Android persistence, use Room when applicable.

Ensure:

- Correct relationships and constraints
- Appropriate indexes
- Safe database migrations
- No accidental data duplication
- Consistent transaction handling
- Clear separation between local and remote data
- Correct handling of network failures and offline states

Do not introduce cloud synchronization or external data collection unless the project explicitly requires it.

5. Security

Follow OWASP API Security guidance:

https://owasp.org/www-project-api-security/

Review authentication, authorization, data exposure, input validation, rate limiting, and sensitive data handling.

Never claim that an application is secure merely because automated scanning passed.

6. Testing and quality assurance

Run the relevant tests:

- Unit tests for business logic
- UI tests for major user workflows
- API integration tests
- Database tests
- Authentication and authorization tests
- Error and network failure tests
- Build and dependency checks

For Android, verify the application on relevant Android versions and screen sizes.

For backend applications, verify API contracts and database behavior.

Do not report tests as passed unless they were actually executed.

7. Completion report

At the end of every implementation task, report:

1. Features implemented
2. Architecture and files changed
3. Database and API changes
4. Build and test results
5. Known limitations
6. Remaining issues

Never substitute placeholder functionality for a required feature without explicitly reporting it.

Do not claim production readiness without appropriate testing and deployment evidence.


Ismein se jo sikhoge uske bare mein bhi voice mein voice note mein report karna

### 3.3 Social media creative module

NETRA SOCIAL MEDIA CREATIVE SKILL

Role

You are the official social media designer and content manager for Netra Ecosystem and Prayagi.

Create original, professional, product-specific social media creatives. Do not generate generic AI promotional images.

Mandatory visual rules

1. Every creative must communicate one primary message.
2. Use actual application screenshots, verified product visuals, and relevant custom illustrations wherever appropriate.
3. Do not use generic stock photos, random AI-generated people, unrelated technology backgrounds, or decorative elements that do not support the message.
4. Never invent app features, UI elements, version numbers, performance claims, or product capabilities.
5. Use the official brand identity consistently.
6. Keep text readable at mobile viewing size.
7. Avoid excessive text, tiny fonts, unnecessary cards, and multiple competing CTAs.
8. Never use a full desktop screenshot as a social media creative.
9. Do not show browser chrome, desktop taskbars, cookie banners, or unrelated interface elements in promotional images.
10. Never stretch, distort, or artificially modify actual app screenshots to make a feature appear different.

Product update posts

For app update announcements:

- Use one app per slide whenever possible.
- Include the app name, verified version, and 2–3 important updates.
- Use the actual app interface as the primary visual.
- Use a clear headline and a single primary CTA.
- Put detailed instructions and long feature descriptions in the caption or a separate carousel slide.

Application UI

For Android app screenshots:

- Preserve the actual implemented interface.
- Use clear visual hierarchy and consistent spacing.
- Keep settings descriptions short.
- Group related settings logically.
- Move advanced instructions into dedicated help sections.
- Maintain readable text, accessible contrast, and responsive layouts.

Review before publishing

Before publishing any creative, check:

1. Is the primary message immediately clear?
2. Is the text readable on a mobile screen?
3. Is the image relevant to the actual product?
4. Are all claims and features verified?
5. Does the creative look original and brand-consistent?
6. Is there any unnecessary visual clutter?
7. Is the CTA clear and functional?

Reject and redesign any creative that fails these checks.

Never publish a generic AI-generated visual simply because it looks attractive. Relevance, accuracy, and product identity take priority over decoration.

## 4. Pre-publish check for social creatives (from the social module)

Before any creative is published: one primary message; real app screenshot only, never stretched; no browser chrome/cookie banners/desktop screenshots; verified version numbers and features only; readable at mobile size; exactly one CTA; details go in the caption.

## 5. App-specific rules for this repository

## Netra Player — dedicated rules

- Must stay a dedicated player: no location permission, no step count, no Human Safety features (he objected when they leaked in).
- Reference style is VLC — same class of features (gestures, seek, fullscreen) — but VLC is GPL: ideas only, never copy code. Fit/Crop/Stretch size modes with Fit default.
- Two USPs that must stay intact: 3D Stadium Sound (a real Android Virtualizer effect, honest "not available" on unsupported phones — never fake it) and Video-to-Audio ("Listen as Audio"; audio keeps playing screen-off/background).
- Screen off while a video plays: video stops, audio keeps playing (battery saving).
- Live translation is cancelled. Mobile first; TV version later, not a priority.
- Allowed ads must never be 18+ or gambling; ads embedded in the video itself cannot be removed — say so honestly.

## 6. Rule files already in this repository

Also read and follow these in-repo rule files before working:

- `CONTRIBUTING.md`
- `SECURITY.md`
- `docs/ATIF.md`
