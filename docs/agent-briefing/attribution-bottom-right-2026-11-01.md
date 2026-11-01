# Map attribution bottom-right verification - 2026-11-01

## Requirement and implementation

- Put the information/attribution button at the bottom-right of the map.
- Keep the 21dp Android / 21pt iOS logo at bottom-left.
- Android native: change programmatic and XML defaults to `Gravity.BOTTOM | Gravity.END`; use 4dp margins on every side, including the programmatic fallback. Preserve explicit app settings.
- Android maps plugin: synchronize the annotated settings input, checked-in KSP builder, XML attribute parser, and default-value tests. Keep explicit custom settings.
- iOS native already defaults to bottom-right. Flutter already requests bottom-right. No changes to these consumers are required for placement.

## Verified locally

- `:TrackAsiaAndroid:assembleDrawableRelease`: PASS with JDK 17 and `-Ptrackasia.abis=none`.
- Java/resources rebuilt from the edited source. The four prebuilt native `.so` files were reused from the previous AAR via a temporary Gradle init script; byte equality verified for all four. No C++ source changed.
- `:TrackAsiaAndroid:testDrawableReleaseUnitTest`, filtered to `TrackAsiaMapOptionsTest` and `UiSettingsTest`: **84 tests, zero failures/errors/skips**. Includes XML defaults, explicit XML overrides, and programmatic fallback placement/margins.
- `check-logo-assets.py --aar ... --apk ...`: all three asset tests and packaged AAR/APK checks PASS. All five density variants retain 21dp artwork.
- Sample `:app:assembleDebug` with the local AAR: PASS. Installed and ran `com.trackasia.sample` on Android 15/API 35, density 2.625, 1080x1920 portrait.
- Light and dark styles: JDI verified the live attached attribution view uses `BOTTOM | END`, with 10px right/bottom gaps (4dp truncated at density 2.625). Logo remains bottom-left, 55x55px = 20.952dp.
- Tapping the bottom-right icon opens the `TrackAsia Android` dialog with `TRACKASIA` and `OSM` attribution entries.

## Evidence

See `attribution-bottom-right-qa-2026-11-01/`:

- `sample-light.png`, `sample-dark.png`: direct emulator screenshots, without compositing.
- `attribution-dialog.png`: actual attribution dialog after tapping the relocated icon.
- `light-runtime.log`, `dark-runtime.log`: actual view bounds, parent bounds, gravity, density and edge gaps.
- `OrnamentRuntimeProbe.java`: reproducible JDI assertions for the two map ornaments; compile/run with JDK 17 and an ADB JDWP forward to the debug sample process.

Local QA artifacts:

- Core AAR SHA256: `1e9a838ff93c2b5a53144af62007781c19fad334fd781bf9d0bbf4c22b891186`.
- Sample APK SHA256: `5a1163253622157e5e9c528fb362bf72b0a6be061ca257089e2d075f86d046b6`.
- Full local command logs: `/tmp/trackasia-attribution-2026-11-01/`.

## Validation boundaries

- The modern `trackasia-maps-android` plugin test command is **BLOCKED before test execution**: Gradle cannot find `com.trackasia.gradle.root`. Its new default/custom-setting tests and synchronized source changes are not claimed as compiled or runtime-tested. The runtime proof above is the native Android SDK consumed by the sample.
- iOS runtime/build was not revalidated in this change; its existing source default remains bottom-right.
- Landscape/RTL and the known sample fragment recreation issue were not revalidated here.
- Source publication is not Maven/CocoaPods/SPM publication. Apps consuming existing published binaries need a subsequent SDK release/dependency update.
- Existing Gradle caches/build outputs and the sample's existing local-AAR QA dependency override are excluded from publication.
