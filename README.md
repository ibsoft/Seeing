# Seeing

Android astronomy observing companion. Native English/Greek interface with the same colours and typography as MarsEvents.

Package `org.ibsoft.seeing`, version 1.2.0 (9), Android 8+. GPS on demand, Android place search, manual coordinates, saved/editable/deletable observing sites, night mode and a bilingual guide.

## Forecast integration

The owner supplied the official fixed-location meteoblue Athens widget embed on 29 December 2026. It is included unchanged as the optional compact summary for the initial site. The full forecast and its explanations are now the default view. Original attribution remains visible. This is a provider-hosted widget, not a local reproduction or a data API. It needs internet. No forecast values are invented, scraped or extracted.

Other locations work through GPS, search or coordinates. The full forecast opens inside the app for their coordinates without requiring a widget code. An optional compact summary requires its own authorised fixed-location widget code from meteoblue's configurator. Do not edit the signed widget parameters to change locations or language. App navigation is bilingual; the supplied widget is English. To change a widget's language, generate a replacement in that language.

The setup page currently requires a meteoblue account, despite the marketing page claiming registration is unnecessary. Seeing includes a code importer that validates HTTPS origin and widget path and preserves the generated URL. Automatic IP-geolocation widgets are rejected for saved sites to avoid showing the wrong observing location.

## Splash and credits

Original AI-generated photographic-style observing scene, subtle fade/zoom, bilingual caption, reduced-motion support and a skip button. Creator credit: Ioannis (Yannis) A. Bouhras / IBSoft. This artwork is illustrative, not an actual sky observation.

## Privacy

Sites and imported embed links are saved in private app preferences; backup disabled. GPS is requested only after tapping Use GPS, stops after a fix/30 seconds or leaving the activity, and never runs in the background. Place search uses the device's Android geocoder. Opening a widget or forecast sends its location to meteoblue. The provider may use cookies and privacy controls; no ad/analytics SDK is included by Seeing.

## Build

JDK 17 and Android SDK required. `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.

## Sources

- https://business.meteoblue.com/products/plug-and-play-visuals/astronomy-seeing-widget
- https://www.meteoblue.com/en/weather/widget/setupseeing/athens_greece_264371
- https://content.meteoblue.com/en/private-customers/website-help/outdoor-and-sports/astronomy-seeing

Independent app by Ioannis (Yannis) A. Bouhras / IBSoft; not an official meteoblue product.

## In-app full forecast (1.0.1)

The widget's More / More days link and the native Full forecast button open the original meteoblue seeing page inside Seeing. Compact summary and Android Back return to the embedded forecast when a widget has been connected. Other destinations open in the external browser. Meteoblue attribution, consent dialogs and access restrictions remain intact. Version 1.0.2 adds a presentation-only focused view hiding site navigation and the AD FREE promotion, with Table and Explanations shortcuts. That earlier focused view did not extract or change forecast values. Version 1.1.0 adds local daily analysis as described below.

Offline forecast caching is not implemented. On 29 December 2026 both the widget and full seeing page returned `Cache-Control: no-store, no-cache, must-revalidate`. Widget conditions prohibit automatic collection of displayed data. Viewing inside the app is not an offline copy. Sources: https://content.meteoblue.com/en/access-options/widget and https://content.meteoblue.com/en/about-us/legal/terms-conditions .

## User-requested local handoff (1.0.5)

Earlier version 1.0.5 added a **Use in PlanetaryAlerts** button (removed in 1.1.0). It reads only visible hourly table rows for the first three days, validates known columns, coordinates, time zone and embedded row timestamps, and stores a minimal numerical snapshot on this device. A signature-protected ContentProvider shares it only with the companion package. The original webpage remains uncached; the snapshot is distinct from an offline webpage. No background collection, account/access bypass, hidden forecast rows or invented weather values are used. Source layouts outside the verified schema are rejected. This change supersedes the older “no extraction” description above for this explicit user action only. Provider/API and redistribution rights are not implied by this private prototype.


## myPlayStore updates — 2026-12-30
Automatic daily update checks and a manual Settings action are integrated. See `docs/APP-UPDATES.md` for network/privacy behavior, notification permissions, API contract and rollout. Core features remain offline. Validation is recorded separately in `docs/UPDATER-VERIFICATION.md`.

## Daily analysis and scrolling (1.1.0)

The location bar is compact and scrolls with the forecast. The visible meteoblue table is analysed locally into calendar-day summaries in English and Greek, with ranges for cloud layers, both seeing indices, arcseconds, jet stream, humidity, temperature and turbulent layers. No additional forecast requests or snapshot sharing occur. Refresh reloads the provider page. Conclusions are planning heuristics, explicitly distinguished from meteoblue ratings, and use only remaining hours with the Sun below −12°. Fog, ground wind, Moon and target altitude are not inferred. Missing values remain unknown; inconsistent row times are excluded with a visible note. The analysis is an in-memory reading, not an archived or offline forecast.

Scientific interpretation: https://content.meteoblue.com/en/private-customers/website-help/outdoor-and-sports/astronomy-seeing

The provider's visible table schema is validated. A changed schema or mismatched location produces no daily analysis rather than fabricated values. Internet is still required for the forecast.

## Full table PNG export

Use **Export table as image** in the bottom row beside the meteoblue link. All available, visible hourly rows and columns are rendered into one PNG, preserving cell colours, displayed values and units, date headings and meteoblue attribution. Android’s document picker lets you choose where to save it without broad storage permission. Export does not unlock hidden rows, fetch additional forecast data, or upload the image. Native forecasts remain dependent on the provider page.

Run the daily analysis / export browser checks with `node tests/daily-analysis.cjs` and Playwright installed. Optional `PLAYWRIGHT_MODULE` and `CHROMIUM_PATH` select a local installation. Fixtures are synthetic; live checks are recorded separately.

## Favourable-condition alerts (1.2.0)

Enable **Favourable-condition alerts** in Settings and permit Android notifications. A freshly loaded, validated table can produce an in-app popup and a notification for the first qualifying window within 12 hours. Two consecutive night-time samples must satisfy the daily analysis criteria. Missing values, daylight and non-consecutive samples never qualify. This describes forecast conditions, not measurements.

A local inexact AlarmManager reminder is scheduled about 30 minutes before the window; Android or Xiaomi power management can delay it. It makes no network request and explicitly identifies the last loaded table. Reminders expire after 12 hours or the window ends. Location changes, disabling alerts, and a fresh page load cancel the previous pending window. New data can schedule a replacement. Notifications and popups are deduplicated per location/day. Boot and app replacement restore only unexpired reminders; force-stop prevents delivery until the app runs again.

Use **Test popup & notification** to check presentation and Android notification permission; test messages are clearly labelled and do not claim favourable weather. Alerts are off by default. Existing table-export and continuous-scrolling features are unchanged.

Android implementation references: https://developer.android.com/develop/background-work/services/alarms and https://developer.android.com/develop/ui/compose/notifications/notification-permission
