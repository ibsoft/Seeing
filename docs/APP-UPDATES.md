# Shared myPlayStore updater

Local Android library copied into the ten standalone app projects in this chat. No account, analytics SDK, API key, location, document contents, journal entries or health data are sent.

## Behavior

- Public origin: https://myplaystore.pyworld.org
- Check at startup when the last attempt was at least 24 hours ago; persistent daily network-constrained JobScheduler job for background checks. Android may defer jobs, especially under battery restrictions or after force-stop.
- Settings → Check for updates opens the update screen and immediately checks; another button permits a manual refresh. Automatic checks can be disabled independently of other reminders.
- Uses each app's verified opaque public listing ID. If unpublished or withdrawn, bounded catalogue discovery matches the exact Android package, never the displayed name. PlanetaryAlerts currently has no published listing.
- Only higher Android version codes with a matching current signer and compatible minimum SDK are offered. Debug builds with a different package/signature do not receive incompatible updates.
- Checks are HTTPS-only, redirect-free, size-bounded (256 KiB) and time-bounded (10 seconds connect/read). API 429 receives a 60-second manual cooldown. Automatic checks never display an error popup.
- A dedicated Android channel posts once per newly available version. Runtime notification permission and channel settings are respected; no record is marked delivered if notifications are blocked. Enabling checks does not bypass Android permissions.
- Download and release-note links open the verified HTTPS app listing in a browser. No APK is downloaded silently and no installation is attempted by the updater.
- Existing core app features remain offline. The store sees the app metadata request and connection IP, like any HTTPS server.
- Updater strings follow the app preference, supporting English/Greek and the French/Spanish locales already available in MarsEvents/JupiterEvents.

## API evidence

Contract inspected in myPlayStore `routes.py` and `repositories/catalogue.py`, then verified against the live public catalogue on 2026-12-30. Existing endpoints are reused without a server change:

`GET /api/v1/apps/<64-character-id>` returns `id`, `package_id`, `version_code`, `version_name`, `min_android`, and `signing_fingerprint` among its public fields.

`GET /api/v1/apps?page=N` returns `items`, `page`, `has_more`, with at most 24 items/page. Withdrawn or unavailable listings are not treated as an up-to-date installation.

The API does not expose release-note text; the app listing displays it. The updater does not scrape HTML.

## Tests and maintenance

The module's JUnit tests cover version ordering (including 64-bit codes), package/signature/minimum-Android checks, ID validation, cached listing lookup, exact package discovery, bounded pagination, unavailable listings, HTTPS enforcement and rate limiting. HappyCoitus includes Android instrumentation tests for notification deduplication, opt-out, persistent scheduling and language selection. Run device tests only on a dedicated emulator.

Each app includes `:store-updates` directly, so it remains independently buildable. The canonical module is in the companion SharedUpdater project; copy changes to all app `store-updates/` directories excluding build output. Never change app signing credentials to add this feature.

## Rollout

Existing installed versions do not have this updater. Users must install the new APK once manually. After that, publishing a higher-version-code APK with the same package and signing certificate allows automatic discovery. Server publication/scanning rules still apply. These builds are not automatically uploaded to the store or installed on the user's phone.
