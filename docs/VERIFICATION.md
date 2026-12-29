# Seeing verification — 29 December 2026

- Debug build, four JUnit tests, and Android lint passed. Initial lint caught an API 27-only theme attribute; it was removed for Android 8.0 compatibility.
- Emulator: API 35. Native UI save/manual coordinates, restart persistence, selected-site persistence, Greek Settings/Guide, and separation of sites from their widget URLs passed.
- Place-name search returned Athens results through Android Geocoder.
- GPS: denial leaves manual entry available; granting permission opens the editor with the emulator provider position and saves it. Emulator returned its default Mountain View position rather than the attempted console override; no phone location was read.
- Live widget: Athens heading and 26 table rows verified using WebView DOM; current dates and actual forecast displayed. An early UI-accessibility probe ran before the widget loaded and was replaced by the completed DOM check. A provider font CORS warning falls back to browser fonts; forecast data renders.
- Offline: native notice displayed and saved locations remain available. Wi-Fi/mobile data settings restored after the emulator test.
- Red mode: native UI and embedded widget switch to red. The native icon was subsequently tinted as well.
- Splash: original generated photographic-style observer/telescope/sky artwork, fade/zoom, creator credit, optional skip. Reduced-motion mode supported in code; not yet device-tested.
- Physical Xiaomi: installed successfully after the user unlocked and allowed USB installation. Photographic splash with creator credit visually verified; live Athens widget heading and 26 table rows verified through WebView DOM. Installed APK SHA-256 matches the deliverable. See xiaomi-verification.json. No physical-phone GPS location read.

## Limitations

The supplied widget is fixed to Athens and English. New sites need their own official generated fixed-location embed code; their full coordinate-based forecast can also be opened in the browser. App UI is English/Greek, but it does not rewrite a signed provider URL to translate its content. Forecasts are online; saved places and the guide work offline. No forecast data API, scraping or offline data export is included.

## 1.0.2 focused forecast

Build, unit tests and lint passed. Live emulator checks passed for the full forecast, seeing indices, jet stream, original explanations, hidden AD FREE banner, visible table and Explanations shortcut. See focus-view-tests.json. Forecasts remain online-only.

Xiaomi installation returned Success for 1.0.2. Post-install visual verification was unavailable because the captured display was black; the blank capture was discarded. Emulator visual verification passed.

## Signed release and Xiaomi screenshots

Release build and lint passed. v2/v3 signature and ZIP alignment verified. Certificate matches the prior Seeing APK; release is non-debuggable. Xiaomi update installation succeeded and ten fresh release screenshots were visually inspected. These supersede the earlier unavailable phone visual check. The original certificate remains Android Debug and is unsuitable for Google Play.

## 1.0.3 Settings and splash

Release build and lint passed; signed with the same existing certificate. Updated successfully on Xiaomi and emulator. Emulator screenshots confirm the €4 support button and creator credits in Settings, and no creator name on the splash. Xiaomi was locked during visual verification. No payment was initiated.

## 1.0.4 offline handling

Release build and lint passed. Emulator offline launch, retry while offline and loss of connectivity show the native notice without browser errors. First retry during reconnection failed; subsequent retry after connectivity settled loaded the forecast, visually verified. Network restored after testing.
