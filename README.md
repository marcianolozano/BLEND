# BLEND — Personal Android DJ Lab

First proof-of-concept Android app. Two independent local-file audio decks, play/pause, equal-power crossfader, and timed 8-second transition. **Not yet beatmatched, phrase-aware, or integrated with YouTube Music catalog playback.**

## Build from your phone
Open **Actions → Build BLEND APK → Run workflow** (or wait for push build). Open the successful run's **Artifacts**, download `BLEND-debug-apk`, extract the ZIP, and install `app-debug.apk` on Android. Android may ask you to authorize installation from your browser/files app.

## Reality check
YouTube Music Premium does not grant a third-party app direct access to protected catalog audio for mixing. The button opens YouTube Music separately; it does not feed either deck.

## Next
Verify APK build and two-deck playback, then iterate on transition analysis and supported music-library integration.
