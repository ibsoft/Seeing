# Seeing

Android astronomy observing companion. Native English/Greek interface with the same colours and typography as MarsEvents.

Package `org.ibsoft.seeing`, version 1.0.2 (3), Android 8+. GPS on demand, Android place search, manual coordinates, saved/editable/deletable observing sites, night mode and a bilingual guide.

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

The widget's More / More days link and the native Full forecast button open the original meteoblue seeing page inside Seeing. Compact summary and Android Back return to the embedded forecast when a widget has been connected. Other destinations open in the external browser. Meteoblue attribution, consent dialogs and access restrictions remain intact. Version 1.0.2 adds a presentation-only focused view hiding site navigation and the AD FREE promotion, with Table and Explanations shortcuts. Forecast values are not extracted or changed.

Offline forecast caching is not implemented. On 29 December 2026 both the widget and full seeing page returned `Cache-Control: no-store, no-cache, must-revalidate`. Widget conditions prohibit automatic collection of displayed data. Viewing inside the app is not an offline copy. Sources: https://content.meteoblue.com/en/access-options/widget and https://content.meteoblue.com/en/about-us/legal/terms-conditions .
