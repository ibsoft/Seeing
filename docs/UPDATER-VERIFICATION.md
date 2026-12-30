# Update integration verification — 2026-12-30

- Package: `org.ibsoft.seeing`; version 1.0.6, code 7.
- Debug APK, release APK and Android lint passed. Build log: `test-results/updater-build.log`.
- Shared updater JUnit suite: 13 passed. Existing core suite: 0 passed (0 means no core test module).
- Release signature v2/v3 and 16 KiB ZIP alignment verified. Signing fingerprint matches the original published apps; see `test-results/updater-release-verification.txt`.
- Live public myPlayStore catalogue matched by exact package; PlanetaryAlerts has no published listing yet and uses bounded discovery when one becomes available.
- Shared HTTPS client: 6 local Postman transport scenarios passed (newer/current/wrong-package/429/503/refused redirect).
- Shared Android updater: 5 emulator notification/scheduling/language cases passed, plus a separate denied-notification-permission case. API 35 emulator only; no physical-phone or all-Android-version claim.
- Live manual API check, native offline-error state and Greek UI verified in HappyCoitus. Signed VenusEvents release verified through Compose Settings and live API.
- No production-server change or store publication in this task. Device installation is recorded separately below.

## Rollout
Install this updater-enabled build once manually. Future higher-version-code releases published to myPlayStore can notify users automatically. Android notification permission, connectivity and battery restrictions control delivery. Downloads and release notes open the HTTPS app listing; installation always requires approval.

## Xiaomi installation
Version 1.0.6 / code 7 installed in place on Xiaomi, without uninstalling or clearing app data. Package metadata verified after installation.
