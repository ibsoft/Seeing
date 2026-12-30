# Seeing 1.2.0 verification

- Debug/release builds, JVM tests and Android lint completed successfully (0 lint errors; non-blocking warnings remain).
- AlertPolicy JVM tests cover expiry, past-window rejection, clock reversal, the 12-hour horizon and 30-minute reminder timing.
- Browser tests cover consecutive favourable samples, gaps, clouds, missing values, daylight and the 12-hour selection horizon, alongside the existing English/Greek rendering and PNG export checks.
- Release signed with the original certificate, package org.ibsoft.seeing, version code 9, non-debuggable.
- Signed release installed on Xiaomi without clearing app data.
- Background reminders use inexact Android alarms. Actual future alarm delivery and reboot restoration were not exercised end-to-end; timing is OS-controlled. The emulator remains unavailable because of host disk space.

## Xiaomi popup and notification

- Enabled favourable-condition alerts using the native Settings switch.
- Used Test popup & notification. Confirmed the popup, Close and View forecast controls visually.
- Expanded the actual Android notification shade and verified Seeing’s “Test observing alert” with “Notifications are working. This is not a forecast.”
- Captured both displays. No favourable weather was fabricated for this test.


- After opening the live forecast with alerts enabled, Settings displayed a current check for the configured location and correctly reported no two consecutive favourable night-time samples in the next 12 hours. No weather alert was fabricated.
- Notification proof is cropped to Seeing’s own notification; unrelated notifications are excluded.
