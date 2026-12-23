[![TrackAsia Logo](https://track-asia.com/assets-v2/images/logo-white.png)](https://track-asia.com/)

# TrackAsia Native

[![Maven Central](https://img.shields.io/maven-central/v/io.github.track-asia/android-sdk?label=android-sdk)](https://central.sonatype.com/artifact/io.github.track-asia/android-sdk)
[![CocoaPods](https://img.shields.io/cocoapods/v/TrackAsia)](https://cocoapods.org/pods/TrackAsia)
[![License](https://img.shields.io/badge/license-BSD--2--Clause-blue.svg)](LICENSE.md)

TrackAsia Native is a free and open-source library for publishing maps in your apps and desktop applications on various platforms. Fast displaying of maps is possible thanks to GPU-accelerated vector tile rendering.

This project originated as a fork of Mapbox GL Native, before their switch to a non-OSS license in December 2020. For more information, see: [`FORK.md`](./FORK.md).

<p align="center">
  <img src="https://user-images.githubusercontent.com/649392/211550776-8779041a-7c12-4bed-a7bd-c2ec80af2b29.png" alt="Android device with TrackAsia" width="24%">   <img src="https://user-images.githubusercontent.com/649392/211550762-0f42ebc9-05ab-4d89-bd59-c306453ea9af.png" alt="iOS device with TrackAsia" width="25%">
</p>

## Getting Started

## Android

Add [the latest version](https://central.sonatype.com/artifact/io.github.track-asia/android-sdk/versions) of TrackAsia Native Android as a dependency to your project.

```gradle
    dependencies {
        ...
        // TrackAsia Android SDK (Maven Central)
implementation 'io.github.track-asia:android-sdk:2.0.3'
implementation 'io.github.track-asia:geojson:2.0.2'
implementation 'io.github.track-asia:turf:2.0.2'
        ...
    }
```

Add a `MapView` to your layout XML file:

```xml
<com.trackasia.android.maps.MapView
    android:id="@+id/mapView"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    />
```

Next, initialize the map in an activity:

<details><summary>Show code</summary>

```kotlin
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import com.trackasia.android.Trackasia
import com.trackasia.android.camera.CameraPosition
import com.trackasia.android.geometry.LatLng
import com.trackasia.android.maps.MapView
import com.trackasia.android.testapp.R

class MainActivity : AppCompatActivity() {

    // Declare a variable for MapView
    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Init TrackAsia
        TrackAsia.getInstance(this)

        // Init layout view
        val inflater = LayoutInflater.from(this)
        val rootView = inflater.inflate(R.layout.activity_main, null)
        setContentView(rootView)

        // Init the MapView
        mapView = rootView.findViewById(R.id.mapView)
        mapView.getMapAsync { map ->
            map.setStyle("https://maps.track-asia.com/styles/v2/streets.json?key=public")
            map.cameraPosition = CameraPosition.Builder().target(LatLng(0.0,0.0)).zoom(1.0).build()
        }
    }

    override fun onStart() {
        super.onStart()
        mapView.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onStop() {
        super.onStop()
        mapView.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }

    override fun onDestroy() {
        super.onDestroy()
        mapView.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }
}
```
</details>

For more information, refer to the [TrackAsia Android Document & Samples](https://github.com/track-asia/trackasia-android-document) or the [TrackAsia Native Android `README.md`](platform/android/README.md).

## iOS

You can find TrackAsia Native iOS on [CocoaPods](https://cocoapods.org/pods/TrackAsia), or integrate it with Swift Package Manager using the [trackasia-gl-native-distribution](https://github.com/track-asia/trackasia-gl-native-distribution) repository. See the [TrackAsia iOS Document & Samples](https://github.com/track-asia/trackasia-ios-document) for step-by-step integration guides.

TrackAsia Native iOS uses UIKit. To integrate it with an UIKit project, you can use

```swift
class SimpleMap: UIViewController, MLNMapViewDelegate {
    var mapView: MLNMapView!

    override func viewDidLoad() {
        super.viewDidLoad()
        mapView = MLNMapView(frame: view.bounds)
        mapView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        view.addSubview(mapView)
        mapView.delegate = self
    }

    func mapView(_: MLNMapView, didFinishLoading _: MLNStyle) {
    }
}
```

You need to create a wrapper when using SwiftUI.

```swift
import TrackAsia

struct SimpleMap: UIViewRepresentable {
    func makeUIView(context _: Context) -> MLNMapView {
        let mapView = MLNMapView()
        return mapView
    }

    func updateUIView(_: MLNMapView, context _: Context) {}
}
```

You might also want to check out the [TrackAsia Native iOS `README.md`](platform/ios/README.md).

## Node.js

The source code of the Node.js bindings [can be found in this repository](https://github.com/track-asia/trackasia-native/tree/main/platform/node).

## Qt

See [`platform/qt`](platform/qt/README.md) in this repository to learn how to integrate TrackAsia Native with a Qt project.

## Other Platforms

TrackAsia Native can also be built on [Linux](platform/linux/README.md), [Windows](platform/windows/README.md) and [macOS](platform/macos/README.md).

## Contributing

> [!NOTE]
> This section is only relevant for people who want to contribute to TrackAsia Native.

TrackAsia Native has at its core a C++ library. This is where the bulk of development is currently happening.

To get started with the code base, you need to clone the repository including all its submodules.

All contributors use pull requests from a private fork. [Fork the project](https://github.com/track-asia/trackasia-native/fork). Then run:

```bash
git clone --recurse-submodules git@github.com:<YOUR NAME>/trackasia-native.git
git remote add origin https://github.com/track-asia/trackasia-native.git
```

Check out issues labelled as a [good first issue](https://github.com/track-asia/trackasia-native/issues?q=is%3Aissue+is%3Aopen+label%3A%22good+first+issue%22).

## Core

- [`CONTRIBUTING.md`](CONTRIBUTING.md)
- [`ARCHITECTURE.md`](ARCHITECTURE.md): architectural notes
- [TrackAsia documentation](https://docs.track-asia.com/)

## Android

Open `platform/android` with Android Studio.

More information: [`platform/android/README.md`](platform/android/README.md).

## iOS

You need to use [Bazel](https://bazel.build/) to generate an Xcode project. Install [`bazelisk`](https://formulae.brew.sh/formula/bazelisk) (a wrapper that installs the required Bazel version). Next, use:

```bash
bazel run //platform/ios:xcodeproj --@rules_xcodeproj//xcodeproj:extra_common_flags="--//:renderer=metal"
xed platform/ios/TrackAsia.xcodeproj
```

To generate and open the Xcode project.

More information: [`platform/ios/README.md`](platform/ios/README.md).

## Other Platforms

See [`/platform`](/platform) and navigate to the platform you are interested in for more information.

## Community & Support

- **Bug reports & feature requests**: use the [issue tracker](https://github.com/track-asia/trackasia-native/issues) of this repository.
- **Integration guides & sample apps**: see the platform document repositories — [Android](https://github.com/track-asia/trackasia-android-document), [iOS](https://github.com/track-asia/trackasia-ios-document), [Flutter](https://github.com/track-asia/trackasia-flutter-document), [React Native](https://github.com/track-asia/trackasia-reactnative-document).
- **Documentation**: [docs.track-asia.com](https://docs.track-asia.com/) · **Website**: [track-asia.com](https://track-asia.com)

## License

**TrackAsia Native** is licensed under the [BSD 2-Clause License](./LICENSE.md).
