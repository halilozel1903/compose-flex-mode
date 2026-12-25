<p align="center">
  <img src="docs/banner.svg" alt="A half-opened foldable standing on a table, a film on the upper half and its controls on the lower half" width="100%">
</p>

<p align="center">
  <a href="https://github.com/halilozel1903/compose-flex-mode/actions/workflows/ci.yml"><img src="https://github.com/halilozel1903/compose-flex-mode/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://jitpack.io/#halilozel1903/compose-flex-mode"><img src="https://jitpack.io/v/halilozel1903/compose-flex-mode.svg" alt="JitPack"></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.5">
  <img src="https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white" alt="minSdk 24">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.12-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License"></a>
</p>

**compose-flex-mode** rearranges a Compose screen when the phone is half folded. You give it two areas, a stage and its controls. Standing on a table like a small laptop, the stage goes above the fold and the controls below it. Held like a book, they sit side by side. Flat, or on a phone without a fold, the two areas share the screen the way you choose. The areas slide to their new places and keep their state.

```kotlin
FlexScaffold(
    stage = { VideoPlayer(player) },
    controls = { PlaybackControls(player, large = isFlexed) },
)
```

## Screenshots

CI captures these from the sample app on Android emulators: a Pixel Fold set to its half-opened state, and a phone. "Dawn to Dusk" is a made-up film drawn by the app.

| Half folded on a table | Touchpad | Hinge angle |
| :---: | :---: | :---: |
| <img src="docs/screenshots/tabletop-player.png" alt="A film above the fold and its playback controls below it" width="260"> | <img src="docs/screenshots/tabletop-touchpad.png" alt="A touchpad below the fold moving a cursor over a color palette above it" width="260"> | <img src="docs/screenshots/tabletop-hinge.png" alt="A dial showing the angle of the hinge" width="260"> |

| Held like a book | Phone without a fold |
| :---: | :---: |
| <img src="docs/screenshots/book-player.png" alt="The film on the left of a vertical fold and its controls on the right" width="420"> | <img src="docs/screenshots/phone-player.png" alt="The same screen on a phone, with the controls under the film" width="200"> |

## What you get

- **`FlexScaffold`** puts a stage and its controls on either side of the fold, clear of the crease.
- **`rememberFlexPosture()`** tells you the posture: `Flat`, `Tabletop` or `Book`, with the bounds of the fold.
- **`FlexTouchpad`** turns the lower half into a touchpad that moves a cursor on the upper half, so nobody has to reach up and tip the device over.
- **`rememberHingeAngle()`** gives the live angle of the hinge for effects. It is null on devices without the sensor.
- **`FlexPostureOverride`** fakes a posture in previews and tests.

## Installation

Add JitPack to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the dependency:

```kotlin
dependencies {
    implementation("com.github.halilozel1903.compose-flex-mode:compose-flex-mode:1.0.0")
}
```

It needs `compileSdk` 37.2 or newer, like the Compose version it is built with.

## Usage

**Choose the layout for a flat screen**

```kotlin
FlexScaffold(
    stage = { VideoPlayer(player) },
    controls = { PlaybackControls(player) },
    // The stage gets 60% of the height. FlatArrangement.Overlay puts the controls over the stage instead.
    flat = FlatArrangement.Stacked(stageFraction = 0.6f),
)
```

**A touchpad on the lower half**

```kotlin
val cursor = rememberFlexCursorState()

FlexScaffold(
    stage = { Map(Modifier.fillMaxSize().flexCursor(cursor, visible = isFlexed)) },
    controls = {
        FlexTouchpad(
            state = cursor,
            modifier = Modifier.fillMaxSize(),
            onClick = { position -> selectPlaceAt(position) },
            onScroll = { delta -> panBy(delta) },
        )
    },
)
```

**An effect that follows the hinge**

```kotlin
val angle by rememberHingeAngle()
val open = angle?.let { hingeProgress(it, from = 90f, to = 180f) } ?: 1f
Image(cover, null, Modifier.graphicsLayer { alpha = open })
```

**A preview of the folded layout**

```kotlin
@Preview(widthDp = 400, heightDp = 800)
@Composable
private fun TabletopPreview() {
    val fold = with(LocalDensity.current) { 400.dp.roundToPx() }
    FlexPostureOverride(FlexPosture.Tabletop(IntRect(0, fold, 10_000, fold))) {
        PlayerScreen()
    }
}
```

## API

| API | What it does |
| --- | --- |
| `FlexScaffold(stage, controls, modifier, flat, animationSpec)` | Lays out both areas for the current posture |
| `FlexScope` | `posture` and `isFlexed` inside either area |
| `FlatArrangement` | `Stacked(stageFraction)` or `Overlay`, for a flat screen |
| `flexBounds(size, posture, flat, positionInWindow, isRtl)` | The layout math on its own, for custom layouts |
| `rememberFlexPosture()` | The posture as `State<FlexPosture>` |
| `FlexPostureOverride(posture) { }` | A fixed posture for previews and tests |
| `rememberHingeAngle()`, `hingeProgress(angle, from, to)` | The hinge angle in degrees, and the same as 0 to 1 |
| `FlexTouchpad`, `FlexCursorState`, `Modifier.flexCursor` | The touchpad, its state and the cursor it moves |

## Good to know

- The activity must handle the fold itself or be recreated by it. Both work, because the posture is read again either way.
- Which hinge angles count as half opened is up to the manufacturer. The library follows what the device reports.

## Sample app

`./gradlew :sample:installDebug` installs three screens: a film player, a palette with a touchpad and a hinge dial. To try them on an emulator, create a foldable device and pick the half-opened posture in its extended controls.

## License

MIT, see [LICENSE](LICENSE).
