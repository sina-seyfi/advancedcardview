# Advanced Card View for Android

This library provides a card surface with configurable fills, strokes, gradients, rounded corners, and inner and outer shadows. **Jetpack Compose is the recommended API.** The library includes the `AdvancedCard` composable and immutable `AdvancedCardStyle` configuration.

The older XML `AdvancedCardView` remains available as a `FrameLayout` compatibility API in this release. New integrations should use Compose.

Minimum API: **21 (Android 5.0)**. License: Apache 2.0.

## Features

- Any number of inner and outer shadow layers in Compose; the legacy XML view supports two of each.
- Solid, linear, radial, and sweep gradients for fills; solid, linear, and sweep gradients for strokes.
- Solid and dashed strokes with configurable caps.
- Different radii for each corner, plus automatic corner modes.
- Compose content slot clipped to the card interior.

## Add the library

Add JitPack to your project repositories:

```groovy
allprojects {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

Add the library dependency:

```groovy
implementation 'com.github.sina-seyfi:AdvancedCardView:1.0.1'
```

In any app module that declares composables, enable Compose in `android.buildFeatures` and apply `org.jetbrains.kotlin.plugin.compose` with the same version as the Kotlin plugin. Add `androidx.activity:activity-compose` if the app uses `setContent` from an Activity.

## Jetpack Compose

`AdvancedCard` takes an `AdvancedCardStyle`, a `Modifier`, and an optional composable content slot. Dimensions are `Dp`; angles are degrees; alpha values are from `0f` to `1f`.

```kotlin
AdvancedCard(
    style = AdvancedCardStyle(
        backgroundType = CardBackgroundType.FillStroke,
        backgroundColor = Color(0xFFF2F2F2),
        strokeWidth = 1.dp,
        strokeColorType = CardColorType.LinearGradient,
        strokeGradientColors = listOf(Color.Cyan, Color.Magenta),
        cornerType = CardCornerType.Circular,
        shadowOuter = listOf(
            CardShadowStyle(
                blur = 12.dp,
                distance = 4.dp,
                alpha = 0.25f,
                color = Color.Black,
                angle = 45f
            )
        )
    ),
    modifier = Modifier.size(160.dp)
) {
    Text("Card content")
}
```

### Compose style reference

The property names below are the Compose equivalents for the legacy XML attributes documented later in this README.

| XML attribute | Compose property |
| --- | --- |
| `background_Type` | `backgroundType: CardBackgroundType` |
| `stroke_Width` | `strokeWidth: Dp` |
| `stroke_Type` | `strokeType: CardStrokeType` |
| `background_ColorType`, `stroke_ColorType` | `backgroundColorType`, `strokeColorType: CardColorType` |
| `background_Color`, `stroke_Color` | `backgroundColor`, `strokeColor: Color` |
| `background_Alpha`, `stroke_Alpha` | `backgroundAlpha`, `strokeAlpha: Float` |
| `background_Gradient_Color*` | `backgroundGradientColors: List<Color>` |
| `stroke_Gradient_Color*` | `strokeGradientColors: List<Color>` |
| `background_Gradient_Angle`, `stroke_Gradient_Angle` | `backgroundGradientAngle`, `strokeGradientAngle: Float` |
| `background_Gradient_OffCenter_X/Y` | `backgroundGradientOffCenterX/Y: Float` |
| `stroke_Gradient_OffCenter_X/Y` | `strokeGradientOffCenterX/Y: Float` |
| `stroke_DashSize`, `stroke_GapSize` | `strokeDashSize`, `strokeGapSize: Dp` |
| `stroke_CapType` | `strokeCapType: CardStrokeCap` |
| `cornerRadius` and per-corner radii | `cornerRadius`, `cornerRadiusTopLeft/TopRight/BottomRight/BottomLeft: Dp?` |
| `corner_Type` | `cornerType: CardCornerType` |
| `shadow[index]_[Inner/Outer]_*` | `shadowInner`, `shadowOuter: List<CardShadowStyle>` |
| `shadow_Outer_Area` | `shadowOuterArea: Dp?` |

Compose shadow lists can contain any number of layers. For compatibility with XML, positions 0 and 1 correspond to XML shadow indexes `0` and `1`; additional Compose entries have no XML counterpart. A layer with `blur = 0.dp` is disabled. `AdvancedCardStyle` copies the lists to keep the style immutable.

Gradient stop lists are the complete, ordered set of stops. Unlike the XML form, Compose does not have a separate `ColorEnd` property. A one-color list is duplicated to form a valid gradient; an empty list uses the default gray color.

### Differences from the FrameLayout API

- `AdvancedCard` is a composable, not a `FrameLayout` or Android `View`. It cannot be placed in XML or receive Android `View` children. Its content slot accepts composables; use `AndroidView` if a screen must host an existing Android `View`.
- Size and placement are controlled with Compose `Modifier` values. Content is clipped to the card interior, and the outer shadow area is reserved as padding for the content slot.
- To change a card, create an updated `AdvancedCardStyle` during recomposition. The style copies its gradient lists into immutable lists.
- Radial gradients are not supported for strokes, matching the XML implementation.
- Compose has no equivalent for the legacy `onTouched_Style`, `onTouched_Animate`, or `onTouched_Duration` attributes. Drive interaction and animation through Compose state, gesture modifiers, and animation APIs.
- The Compose `strokeWidth` default is `0.dp`, matching the current implementation. Set it explicitly when a visible stroke is needed.

## Legacy XML `AdvancedCardView` reference

The XML API remains available for existing applications until the next library version. `AdvancedCardView` extends `FrameLayout`, so it can contain Android child views. Apply the attributes below to the XML view. Compose equivalents are shown in each section.

```xml
<com.sinaseyfi.advancedcardview.AdvancedCardView
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <!-- Android child views -->

</com.sinaseyfi.advancedcardview.AdvancedCardView>
```

### `app:background_Type`

Selects which surfaces are drawn:

- `fill` (default): fill only.
- `stroke`: stroke only.
- `fill_stroke`: both.

When set to `fill`, stroke settings do not draw a stroke. When set to `stroke`, fill settings do not draw a fill.

**Compose:** `backgroundType = CardBackgroundType.Fill`, `.Stroke`, or `.FillStroke`.

```kotlin
AdvancedCardStyle(backgroundType = CardBackgroundType.FillStroke)
```

### `app:stroke_Width` and `app:stroke_Type`

`stroke_Width` is the stroke width in dp. `stroke_Type` is `solid` (default) or `dash`.

**Compose:** `strokeWidth: Dp` and `strokeType = CardStrokeType.Solid` or `.Dash`. The current Compose default width is `0.dp`.

```kotlin
AdvancedCardStyle(
    backgroundType = CardBackgroundType.Stroke,
    strokeWidth = 2.dp,
    strokeType = CardStrokeType.Dash
)
```

### `app:[background/stroke]_ColorType`

Choose a color type independently for the fill and stroke:

- `solid` (default)
- `gradient_linear`
- `gradient_radial` (fill only)
- `gradient_sweep`

**Compose:** Set `backgroundColorType` and/or `strokeColorType` to `CardColorType.Solid`, `.LinearGradient`, `.RadialGradient`, or `.SweepGradient`. `RadialGradient` on a stroke is unsupported.

```kotlin
AdvancedCardStyle(
    backgroundColorType = CardColorType.LinearGradient,
    strokeColorType = CardColorType.SweepGradient
)
```

### `app:[background/stroke]_Color` and `app:[background/stroke]_Alpha`

For a solid color, `background_Color` and `stroke_Color` choose the colors. `background_Alpha` and `stroke_Alpha` set opacity and also affect gradient colors. The configured alpha is multiplied by any alpha in the color itself.

**Compose:** Use `backgroundColor`, `strokeColor`, `backgroundAlpha`, and `strokeAlpha`.

```kotlin
AdvancedCardStyle(
    backgroundColor = Color(0xCCFFFFFF),
    backgroundAlpha = 0.8f,
    strokeColor = Color.Gray,
    strokeAlpha = 0.5f
)
```

### `app:[background/stroke]_Gradient_Color[index/End]`

XML supports `Color0` through `Color6` and `ColorEnd`. The indexed colors are collected in order. If `ColorEnd` is omitted, the XML view repeats `Color0` at the end. Programmatic XML-view users can provide an arbitrary number of colors through the `*_Gradient_Colors` properties.

**Compose:** `backgroundGradientColors` and `strokeGradientColors` each contain the full ordered color list. There is no separate `ColorEnd`; provide all the stops you want in the list.

```kotlin
AdvancedCardStyle(
    backgroundColorType = CardColorType.LinearGradient,
    backgroundGradientColors = listOf(Color(0xFFA53AC3), Color(0xFF8441AE)),
    strokeColorType = CardColorType.SweepGradient,
    strokeGradientColors = listOf(Color.Red, Color.Yellow, Color.Green, Color.Blue)
)
```

### `app:[background/stroke]_Gradient_Angle`

Angles range from 0 to 360 degrees and rotate clockwise. In XML, 0 degrees points upward. The same angle convention applies to shadow angles.

![Gradient angle](/screens/angles.png)

**Compose:** `backgroundGradientAngle` and `strokeGradientAngle` are degree values.

```kotlin
AdvancedCardStyle(backgroundGradientAngle = 90f, strokeGradientAngle = 180f)
```

### `app:[background/stroke]_Gradient_OffCenter_[X/Y]`

Radial and sweep gradients default to the center of the card. Off-center multipliers range from -1 to 1; zero keeps the center unchanged.

![Gradient off-center](/screens/offcenter.png)

**Compose:** Use `backgroundGradientOffCenterX/Y` and `strokeGradientOffCenterX/Y`.

```kotlin
AdvancedCardStyle(
    backgroundGradientOffCenterX = 0.25f,
    backgroundGradientOffCenterY = -0.2f
)
```

### `app:stroke_DashSize`, `app:stroke_GapSize`, and `app:stroke_CapType`

For a dashed stroke, configure the dash length, gap length, and cap style (`square`, `butt`, or `round`).

![Dashed stroke](/screens/dashed.png)

**Compose:** Use `strokeDashSize`, `strokeGapSize`, and `strokeCapType = CardStrokeCap.Square`, `.Butt`, or `.Round`.

```kotlin
AdvancedCardStyle(
    strokeType = CardStrokeType.Dash,
    strokeDashSize = 8.dp,
    strokeGapSize = 4.dp,
    strokeCapType = CardStrokeCap.Round
)
```

### `app:cornerRadius` and per-corner radius attributes

`cornerRadius` sets the base radius. `cornerRadius_TopLeft`, `cornerRadius_TopRight`, `cornerRadius_BottomRight`, and `cornerRadius_BottomLeft` override individual corners.

```xml
<com.sinaseyfi.advancedcardview.AdvancedCardView
    android:layout_width="128dp"
    android:layout_height="128dp"
    app:background_Type="stroke"
    app:stroke_Color="#808080"
    app:cornerRadius="64dp"
    app:cornerRadius_TopRight="16dp" />
```

**Compose:** Use `cornerRadius` and any specific `cornerRadiusTopLeft`, `cornerRadiusTopRight`, `cornerRadiusBottomRight`, and `cornerRadiusBottomLeft` values. Specific values override the base radius.

```kotlin
AdvancedCard(
    style = AdvancedCardStyle(
        backgroundType = CardBackgroundType.Stroke,
        strokeColor = Color(0xFF808080),
        cornerRadius = 64.dp,
        cornerRadiusTopRight = 16.dp
    ),
    modifier = Modifier.size(128.dp)
)
```

![Different corner radii](/screens/corner_radius_example.png)

### `app:corner_Type`

Corner modes are `custom` (default), `rectangular`, `circular`, `third`, and `quarter`. The automatic modes calculate a base radius from the card's minimum edge: half, one third, or one quarter. Explicit per-corner radii override that base in the current implementation.

![Corner types](/screens/corner_type.png)

**Compose:** Set `cornerType` to `CardCornerType.Custom`, `.Rectangular`, `.Circular`, `.Third`, or `.Quarter`.

```kotlin
AdvancedCardStyle(cornerType = CardCornerType.Circular)
```

### `app:shadow[index]_[Inner/Outer]_[Blur/Distance/Alpha/Color/Angle]`

XML supports two independently configured shadows of each type, indexed `0` and `1`. Each shadow has:

- `Blur`: blur radius. XML requires this attribute for the shadow to be drawn.
- `Distance`: offset magnitude.
- `Alpha`: opacity from 0 to 1.
- `Color`: shadow color.
- `Angle`: direction in degrees, using the same clockwise convention as gradients.

**Compose:** `shadowOuter` and `shadowInner` are lists of `CardShadowStyle`. Compose supports any number of layers; list positions 0 and 1 map to XML indexes 0 and 1. A `blur` of `0.dp` disables that layer.

```kotlin
AdvancedCardStyle(
    shadowOuter = listOf(
        CardShadowStyle(
            blur = 8.dp,
            distance = 4.dp,
            alpha = 0.2f,
            color = Color.Black,
            angle = 45f
        ),
        CardShadowStyle(blur = 4.dp, color = Color.White, angle = 225f),
        CardShadowStyle(blur = 2.dp, distance = 1.dp, alpha = 0.1f, color = Color.Blue)
    ),
    shadowInner = listOf(CardShadowStyle(blur = 6.dp, alpha = 0.15f))
)
```

### `app:shadow_Outer_Area`

Outer shadows are drawn within the view bounds. The outer area reserves inset space so the shadows are not clipped and the FrameLayout's children are padded inward. If an outer shadow is configured and this attribute is omitted, the XML view uses 8dp.

![Outer shadow area](/screens/shadow_outer_area.png)

**Compose:** `shadowOuterArea` reserves the same space around the card and pads the content slot. If omitted while an outer shadow has positive blur, Compose also defaults to 8dp. Set it explicitly when a different inset is needed.

```kotlin
AdvancedCardStyle(
    shadowOuterArea = 12.dp,
    shadowOuter = listOf(CardShadowStyle(blur = 8.dp, distance = 10.dp))
)
```

For most cases, 8dp is enough when the shadow distance is below 8dp. Increase the area when the shadow extends farther. Compose callers can apply their own content `Modifier.padding` for additional layout spacing.

## Acknowledgements

Thank you for using Advanced Card View.

## Legacy view lifecycle

`AdvancedCardView` remains available for existing XML applications in this version. It is a `FrameLayout` and accepts Android child views. The library is moving to the Compose API and the FrameLayout-based `AdvancedCardView` will be removed in the next version. Migrate new screens to `AdvancedCard`; plan to migrate existing XML screens before upgrading to that version.

