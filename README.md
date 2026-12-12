# MULTI MORTAL

Android app scaffold for managing multiple Muse personal-AI account sessions and a multi-agent discussion workspace.

## Current scope
- Local account labels (maximum 19).
- Account selection UI.
- Discussion-room UI and interaction design.
- Android build through GitHub Actions.

## Important limitations
This is an early UI scaffold, not an official Meta/Muse integration. It does not authenticate with Muse, store passwords/cookies/tokens, isolate real browser profiles, send messages to Muse, or retrieve agent replies. Automated multi-account operation must wait for an authorized, documented integration method. No private endpoints, credential scraping, or authentication bypasses are used.

## Build
Pushes to `main` trigger the Android debug build. The APK is uploaded as a workflow artifact when the build succeeds.
