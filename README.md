# JTGG ENTERPRISE — official Android app

**Package:** `com.jtggenterprise.app` · **Version:** 1.0 (1) · **License:** MIT
**minSdk 26, targetSdk 34.** Free. No accounts, no ads, no tracking.

Video Recording. Music Playing. Lights Flickering.

The JTGG ENTERPRISE app puts the house in your pocket.

- **HUB** — the live JTGG Hub ([jtgg-enterprise-4cc26.web.app](https://jtgg-enterprise-4cc26.web.app)) in a WebView: every service JTGG runs, with live status, the public site, and the mission.
- **MUSIC** — the JTGG music platform ([jtggenterprise.duckdns.org/music.html](https://jtggenterprise.duckdns.org/music.html), 31 tracks across 12 albums) in a WebView.
- **ABOUT** — native: the mission in full, a live check of every JTGG service straight from your phone, and links to open the Hub or the Music page in the browser.

JTGG links stay inside the app's WebViews; anything else opens in the browser. Back goes back through WebView history first. An offline notice appears when there is no connection.

## Privacy — what the app collects

Nothing. The app has no accounts, no ads, no tracking SDKs, and asks for no permissions beyond internet access. The only data that leaves the phone is loading the Hub and music pages and the five service-status checks (plain HTTPS requests to JTGG's own services). See the privacy policy at <https://jtggenterprise.duckdns.org/privacy.html>.

## Building

Open in Android Studio, or from the command line:

```sh
./gradlew :app:assembleDebug
```

Gradle 8.7, Android Gradle Plugin 8.5.2, Kotlin 1.9.24. (No `gradlew` launcher is bundled in this repo — Android Studio generates one, or run `gradle wrapper` once.)

The app deliberately uses **no AndroidX** (framework `Activity`, `WebView`, `HttpURLConnection` only) and its only dependency is the Kotlin standard library (Apache 2.0). There are no proprietary libraries, no ads, and no tracking.

## Release signing

Release builds are signed with a dedicated upload key held by JTGG (the Muse for `jtggenterprise@gmail.com`). The debug keystore is **not** in this repo and must never sign a release. The same release key signs every store release, forever — see `fastlane/` metadata and the release notes in each GitHub Release.

## F-Droid

This repo carries fastlane metadata under `fastlane/metadata/android/en-US/` (title, short and full description, icon, feature graphic, screenshots). F-Droid builds the app from source with Gradle. Expected anti-feature: **NonFreeNet** — the app connects to JTGG's own network services (Hub, Jellyfin, FileBrowser, music), which F-Droid flags as depending on a specific non-free network service. That is disclosed, not hidden. The app itself contains no ads, no tracking, and no non-free dependencies.

## About JTGG Enterprises

JTGG Enterprises exists to empower workspaces, so people can truly encounter their work. Lights out... Cameras off... Music fades...
