# Spam Reporter (version 0.1, not yet compiled or tested on a phone)

Records unknown callers, blocks the ones you choose and pre-fills a complaint SMS to 1909.
It has no internet permission; data stays on the phone.

## Build
Android Studio: open this folder, let it sync, then Run on a phone connected by USB.
GitHub instead: upload this folder (including .github) to a repository, open Actions,
run "Build APK", download the artifact and install the APK.

## Set up
1. Open the app, allow notifications, tap "Turn on call screening".
2. Send FULLY BLOCK to 1909 if you have not registered for DND.

## Test
Call from a number not in your contacts. Check the notification, then Block and report.
Call again: it should be rejected. Unblock it from the main screen afterwards.

## Limits
- You tap Send yourself. Check the operator's reply to confirm the complaint registered.
- Saved contacts are not screened.
- Only one call screening app can be active, so this may replace Truecaller or similar in that role.
- Operators may not accept complaints about missed calls.
