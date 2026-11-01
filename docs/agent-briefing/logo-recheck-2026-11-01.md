# TrackAsia map watermark: publication recheck

Date: 2026-11-01 (Asia/Ho_Chi_Minh)

The user authorized a source push after a successful logo-specific recheck.
The target remains 21dp on Android and 21pt on iOS, reduced from 35dp/35pt.
This concerns the in-map watermark, not launcher icons or sample header logos.

## Source scope

- Native Android: five density resources, 21/32/42/63/84 pixels.
- Native iOS: two image sets, each with 21/42/63-pixel embedded images at
  1x/2x/3x and 21pt logical dimensions.
- `trackasia-maps-android`: matching resources in both `sdk` and `plugin-logo`.
  Its baseline mdpi resources were already 21x21 pixels; this change synchronizes
  their artwork bytes with the reduced native core rather than shrinking those
  two copies from 35dp.
- Android/iOS regression assertions and `scripts/check-logo-assets.py`.

Both Android implementations size the watermark using its drawable dimensions
and wrap-content layout, so reducing the core resources changes the default
without requiring a host application layout override. No map rendering,
navigation, attribution visibility, or public API logic changes are included.

## Fresh verification

1. `python3 scripts/check-logo-assets.py`: all three source tests pass, including
   equality with the two duplicate Android resource sets.
2. The local core AAR contains all five reduced resources, byte-identical to
   source. The checker now rejects an AAR containing different logo bytes.
3. Rebuilt the Android sample with `:app:assembleDebug` and the local AAR:
   BUILD SUCCESSFUL. The APK contains the reduced logo at every density.
4. Independently decoded all five APK PNGs with Pillow and compared RGBA pixels
   to source: exact matches. APK PNG encoding may differ because of Android
   resource processing; dimensions alone are not used for this artwork check.
5. Native `:TrackAsiaAndroid:verifyDrawableReleaseResources
   -Ptrackasia.abis=none`: BUILD SUCCESSFUL. This is a resource verification,
   not a fresh native C++ rebuild. The existing verified AAR/native libraries
   were reused for the sample; no C++ sources changed.
6. Recompiled the full iOS asset catalog with `actool` for the simulator.
   Checked compiled logo renditions at 1x/2x/3x: all resolve to 21pt.
7. Installed and ran the local-AAR sample on an Android 15/API 35 ARM64 emulator
   (`Pixel_9_Pro_XL` AVD, display override 1080x1920, density 420 / 2.625).
   Inspected a populated map around City Gate, Ho Chi Minh City.
8. Measured the SDK's attached, visible `logoView` through a debug probe:
   55x55px / 2.625 = approximately 20.952dp. Checked light/dark portrait,
   retaining the watermark and attribution control. The fresh rotation check
   encountered a sample lifecycle failure, isolated below.

Selected portable evidence is committed under `logo-21-qa-2026-11-01/`:
asset/package checks, APK pixel comparisons, runtime size measurements,
screenshots, and the debug measurement probe. Raw build logs and temporary
device dumps remain local and are not part of the source push.

## Artifact identities

- Local core AAR SHA256:
  `7eea7a62cc6879e65cfde2ce3f0617ca84ea0fbcaccb75e73f3b626f13ccce4d`.
- Sample APK SHA256 used for the populated light/dark portrait captures:
  `410463d4cbc8685e2a491543ba060830f3e02cbd1537805e5537981749d22c5a`.
- Sample APK SHA256 after restoring the 21dp build following the control test:
  `73c7a3370ffe1d64bf22696b4091a3d3b57c9c3118041fd992e39c8e03ad9a81`.
  Both APKs passed the logo artwork checks. The committed portrait captures and
  portrait measurements refer to the first APK; `asset-check.txt` records the
  final rebuilt APK. The rebuild changed `classes.dex`, not packaged logo pixels.

## Runtime measurement reproduction

For an installed, debuggable sample displaying a map, compile the evidence
directory's `LogoRuntimeProbe.java` with a JDK supporting JDI. Forward an unused
localhost port to the sample PID using `adb forward tcp:8701 jdwp:<PID>`, then
run `java -cp <compiled-probe-directory> LogoRuntimeProbe 8701`. The probe checks
the actual attached SDK image view's dimensions, density, and visibility.
Remove the adb forwarding when finished. This is a debug measurement tool, not
a production application dependency.

## Remaining gates and exclusions

- Full iOS map runtime acceptance is still outstanding. The earlier sample and
  framework builds were blocked by missing repository inputs
  (`platform/ios/app/Info.plist` and
  `platform/darwin/test/MLNDocumentationGuideTests.swift`). Asset catalog
  compilation is not equivalent to a successful iOS map sample run.
- Android platform instrumentation and the duplicate SDK's Gradle tests were
  previously blocked by Kotlin compiler/plugin-resolution failures. No claim
  that those suites passed is made by this recheck.
- The sample initially remained on its default/out-of-coverage camera and
  logged a navigation setup error. Selecting a City Gate search result moved
  the map to the test area. No unrelated sample/navigation fix is included.
- Rotation after repeated bottom-tab navigation crashes the local-AAR sample
  with `Fragment androidx.navigation.fragment.NavHostFragment did not create
  a view`. A controlled AAR restoring only the five original 35dp logo PNGs
  reproduces the same failure. All other AAR entries, including Java classes
  and native libraries, are identical. This isolates that failure from the
  logo resizing; fresh landscape acceptance is NOT claimed. See
  `logo-21-qa-2026-11-01/rotation-control.txt`. Do not infer this is a universal
  SDK rotation failure: the sample's local-AAR harness has its own dependency
  configuration. No lifecycle fix is included in the logo source push.
- The sample's local-AAR Gradle harness remains a local QA change. Its configured
  origin is a private non-GitHub server; it is not part of the two core GitHub
  pushes.
- Native tracked build/cache outputs and untracked generated binaries are
  preserved and excluded. Earlier raw QA files remain local unless explicitly
  selected for this evidence set.
- A GitHub source push does not publish Maven/CocoaPods/SPM artifacts or update
  Flutter/React Native consumers. SDK release and consumer dependency updates
  remain separate work. Do not label the cross-platform SDK release accepted
  until the iOS runtime gate is satisfied.
