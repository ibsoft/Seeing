# Seeing 1.1.0 verification

- Android debug/release builds, JUnit and lint completed successfully (lint has existing non-blocking warnings).
- Browser fixture checks passed for cloud/seeing classification, missing values, conservative jet-stream limits, contiguous windows, solar altitude, local date grouping, English/Greek, duplicate insertion prevention and unfamiliar schema rejection.
- PNG fixture export passed: full width/all rows and valid PNG signature; wrong location rejected.
- Live meteoblue table was parsed in the Android emulator. Daily cards rendered; an inconsistent provider timestamp was excluded with a visible note.
- Vertical swiping moved the location card away with the table; one continuous forecast scroll.
- Signed release identity and non-debuggable state verified; certificate unchanged.

## Xiaomi release checks

- Seeing 1.1.0 (version code 8) installed successfully, preserving app data.
- Real provider table exported through Android’s Save dialog to Downloads/Seeing-forecast-2026-12-30.png.
- Saved PNG pulled back and decoded successfully: 1147 × 5950 pixels, 1,639,893 bytes. Visually inspected header and all 14 columns; complete loaded date range included.
- Final footer revision visually verified on Xiaomi: attribution on the left and export on the right, in one row beneath the whole forecast.

## Emulator limitation

Earlier live-table parsing and continuous-scroll checks passed. The emulator later exited; restart was blocked by the host’s low disk space. Final native export saving was verified on the Xiaomi instead. No user files or emulator data were deleted.

