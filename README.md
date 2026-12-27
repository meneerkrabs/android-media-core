# android-media-core

Kotlin policy for track selection and side-loaded subtitles. No player, network
access or Android context is required. The library uses the Kotlin standard
library and has no Media3 dependency.

## Build and test

Use JDK 17, Gradle 8.14.3 and an Android SDK with platform 36 and build-tools
35.0.0 (`ANDROID_HOME`). The build uses Android Gradle Plugin 8.11.0, Kotlin
1.9.25 and JUnit 4.13.2 (tests only).

```sh
gradle clean testReleaseUnitTest assembleRelease
```

Copy `build/outputs/aar/android-media-core-release.aar` to `app/libs/` and
retain the MIT license with your distribution. In the Android app module
(minSdk 26 or higher), add:

```kotlin
dependencies {
    implementation(files("libs/android-media-core-release.aar"))
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.25")
}
```

## Usage

```kotlin
import io.github.meneerkrabs.media.TrackPolicy

val ref = TrackPolicy.parseTrackRef("audio:1:2", "audio")
val mime = TrackPolicy.subtitleMime(null, "captions.srt?lang=en")
```

A reference contains nonnegative group and track indices. The caller supplies
the exact channel prefix and must check the indices against the current track
snapshot. A missing or blank text ID means off (`isDisableTextSelection`);
other invalid IDs return null and should be ignored.

Recognized subtitle formats override the file extension. The fallback is WebVTT.
`shouldRetryWithoutSubtitles` checks error strings for subtitle parser failures;
the caller tracks whether it already retried and performs playback recovery.

MIT © 2026 meneerkrabs. See [LICENSE](LICENSE).
