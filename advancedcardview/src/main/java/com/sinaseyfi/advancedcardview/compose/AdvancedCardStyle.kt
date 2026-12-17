package com.sinaseyfi.advancedcardview.compose

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Collections

/** Fill, stroke, or both. */
enum class CardBackgroundType {
    Fill,
    Stroke,
    FillStroke
}

/** Color source used for either the fill or the stroke. */
enum class CardColorType {
    Solid,
    LinearGradient,
    RadialGradient,
    SweepGradient
}

enum class CardStrokeType {
    Solid,
    Dash
}

enum class CardStrokeCap {
    Square,
    Butt,
    Round
}

enum class CardCornerType {
    Custom,
    Rectangular,
    Circular,
    Third,
    Quarter
}

/** Values for one shadow layer. A zero blur disables this layer. */
@Immutable
data class CardShadowStyle(
    val blur: Dp = 0.dp,
    val distance: Dp = (-1).dp,
    val alpha: Float = 1f,
    val color: Color = Color.Black,
    val angle: Float = 0f
)

/**
 * Two independent layers supported for one shadow type. `first` maps to the
 * legacy XML index 0 and `second` maps to index 1; they are not gradient-style
 * start and end values.
 */
@Immutable
data class CardShadowPair(
    val first: CardShadowStyle = CardShadowStyle(),
    val second: CardShadowStyle = CardShadowStyle()
)

/**
 * Immutable drawing configuration for [AdvancedCard](AdvancedCard.kt).
 * Dimensions use dp, alpha values use the 0f..1f range, and angles use degrees.
 * Gradient stop lists are the complete sequence of colors used by the Compose
 * renderer; the XML-only ColorEnd attribute is not needed here.
 */
@Immutable
class AdvancedCardStyle(
    val backgroundType: CardBackgroundType = CardBackgroundType.Fill,
    val backgroundColorType: CardColorType = CardColorType.Solid,
    val backgroundColor: Color = Color.White,
    val backgroundAlpha: Float = 1f,
    backgroundGradientColors: List<Color> = emptyList(),
    val backgroundGradientAngle: Float = 0f,
    val backgroundGradientOffCenterX: Float = 0f,
    val backgroundGradientOffCenterY: Float = 0f,
    val strokeType: CardStrokeType = CardStrokeType.Solid,
    val strokeColorType: CardColorType = CardColorType.Solid,
    val strokeColor: Color = Color(0xFF808080),
    val strokeAlpha: Float = 1f,
    val strokeWidth: Dp = 0.dp,
    val strokeDashSize: Dp = 8.dp,
    val strokeGapSize: Dp = 8.dp,
    val strokeCapType: CardStrokeCap = CardStrokeCap.Butt,
    strokeGradientColors: List<Color> = emptyList(),
    val strokeGradientAngle: Float = 0f,
    val strokeGradientOffCenterX: Float = 0f,
    val strokeGradientOffCenterY: Float = 0f,
    val cornerRadius: Dp? = null,
    val cornerRadiusTopLeft: Dp? = null,
    val cornerRadiusTopRight: Dp? = null,
    val cornerRadiusBottomRight: Dp? = null,
    val cornerRadiusBottomLeft: Dp? = null,
    val cornerType: CardCornerType = CardCornerType.Custom,
    val shadowOuter: CardShadowPair = CardShadowPair(),
    val shadowInner: CardShadowPair = CardShadowPair(),
    val shadowOuterArea: Dp? = null
) {
    val backgroundGradientColors: List<Color> = immutableCopy(backgroundGradientColors)
    val strokeGradientColors: List<Color> = immutableCopy(strokeGradientColors)

    private companion object {
        fun <T> immutableCopy(values: List<T>): List<T> =
            Collections.unmodifiableList(ArrayList(values))
    }
}
