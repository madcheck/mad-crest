# 1-800-AGENT

**The crest on the home screen. The auditor in the terminal.**

**1-800-AGENT** is the link on the home screen — a one-screen Android companion for **MAD SEAT / MAD PHONE**. It does exactly one job: it sits on the Android home screen wearing the MAD verdict-stamp crest, shows the seat status, and — one tap — calls your agent. No terminal on the label: the engine room stays under the hood, the name on the door is the number.

No feed. No dashboard. No dead ends. A door, with a crest on it.

## What it does

- Shows the MAD crest and one status line: whether **Termux** is installed on the phone.
- One big action — **CALL YOUR AGENT** — fires Termux's RUN_COMMAND door: the seat starts silently in the background and the phone opens in the browser. **Nobody opens a terminal to get to the phone.** If the silent start is ever refused, the tap falls back to opening Termux directly — the old path — rather than dead-ending.
- **If Termux is not installed**, the same tap opens the MAD install page — https://madcheck.xyz — in the browser. The screen says so before you tap. Nothing dead-ends.

That is the whole app. Anything more would be decoration, and decoration doesn't grade.

## The receipts

- **One permission.** `com.termux.permission.RUN_COMMAND` — Termux's own gate for the silent start, and nothing else. Check it: `app/src/main/AndroidManifest.xml`.
- **No account, no tracking, no analytics.** There is nothing to phone home to.
- **No network calls of its own.** The install-page fallback is an `ACTION_VIEW` intent — your browser makes that call, not this app.
- **Zero third-party dependencies.** Plain Android API, one activity, `minSdk 24`. The dependency block in `app/build.gradle` is empty on purpose.
- The only package the app ever looks up is `com.termux`, declared in `<queries>` — Android 11+ package visibility, scoped to exactly one name.

## Build

CI builds the debug APK on every push (`.github/workflows/build.yml`, JDK 17 + Gradle 8.9) and uploads it as the `mad-crest-debug-apk` artifact.

Locally, with an Android SDK and Gradle 8.9:

```
gradle assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Support

**Support on this app is FREE.** Forever, not as a promo. If the crest misbehaves, write to **madcheck@proton.me** with the phone model and Android version and it gets fixed or the failure gets printed honestly. The verdict is the product; the door stays free.

## Booking

This build is desk work for the MAD×FLOW node, booked in USDG or RCPT — see `BOOKING.md`. Support is not part of the booking; support is free (above).

## License

MIT. See `LICENSE`.
