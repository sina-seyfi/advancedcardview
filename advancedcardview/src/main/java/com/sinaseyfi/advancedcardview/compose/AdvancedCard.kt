package com.sinaseyfi.advancedcardview.compose

import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.sqrt
import androidx.compose.ui.graphics.toArgb

/**
 * Compose counterpart of [com.sinaseyfi.advancedcardview.AdvancedCardView].
 * The outer area is reserved for drop shadows; [content] is clipped to the
 * inner card shape and receives the same inset behavior as FrameLayout children.
 */
@Composable
fun AdvancedCard(
    style: AdvancedCardStyle,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val outerArea = remember(style, density) {
        val hasOuterShadow = style.shadowOuter.first.blur > 0.dp || style.shadowOuter.second.blur > 0.dp
        val configured = style.shadowOuterArea
        when {
            configured == null && hasOuterShadow -> 8.dp
            configured == null -> 0.dp
            configured.value == -1f && hasOuterShadow -> 8.dp
            configured.value == -1f -> 0.dp
            configured.value < 0f -> 0.dp
            else -> configured
        }
    }
    val strokeWidth = remember(style, density) {
        if (style.backgroundType == CardBackgroundType.Stroke ||
            style.backgroundType == CardBackgroundType.FillStroke
        ) {
            with(density) { style.strokeWidth.toPx().coerceAtLeast(0f) }
        } else {
            0f
        }
    }
    val contentShape = remember(style, strokeWidth) {
        AdvancedCardContentShape(style, strokeWidth)
    }

    Box(
        modifier = modifier.drawWithCache {
            val renderer = AdvancedCardRenderer(style, density, outerArea)
            onDrawBehind {
                drawIntoCanvas { canvas ->
                    renderer.draw(canvas.nativeCanvas, size)
                }
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerArea)
                .clip(contentShape),
            content = content
        )
    }
}

private class AdvancedCardContentShape(
    private val style: AdvancedCardStyle,
    private val strokeWidth: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: Density
    ): Outline {
        val radii = cardCornerRadii(style, size.width, size.height, density, strokeWidth)
        val left = strokeWidth.coerceAtMost(size.width / 2f)
        val top = strokeWidth.coerceAtMost(size.height / 2f)
        val right = (size.width - strokeWidth).coerceAtLeast(left)
        val bottom = (size.height - strokeWidth).coerceAtLeast(top)
        return Outline.Rounded(
            RoundRect(
                left = left,
                top = top,
                right = right,
                bottom = bottom,
                topLeftCornerRadius = CornerRadius(radii[0], radii[0]),
                topRightCornerRadius = CornerRadius(radii[1], radii[1]),
                bottomRightCornerRadius = CornerRadius(radii[2], radii[2]),
                bottomLeftCornerRadius = CornerRadius(radii[3], radii[3])
            )
        )
    }
}

private class AdvancedCardRenderer(
    private val style: AdvancedCardStyle,
    private val density: Density,
    outerAreaDp: Dp
) {
    private val area = with(density) { outerAreaDp.toPx() }
    private val strokeWidth = with(density) { style.strokeWidth.toPx().coerceAtLeast(0f) }

    fun draw(canvas: android.graphics.Canvas, size: Size) {
        if (size.width <= 0f || size.height <= 0f) return

        drawBackground(canvas, size)
        drawStroke(canvas, size)
        drawShadows(canvas, size)
    }

    private fun drawBackground(canvas: android.graphics.Canvas, size: Size) {
        if (!canDrawBackground()) return

        val path = roundRectPath(size.width, size.height, area, backgroundRadii(size))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.FILL
            color = this@AdvancedCardRenderer.style.backgroundColor.toArgb()
            alpha = alphaToByte(this@AdvancedCardRenderer.style.backgroundAlpha)
            shader = createShader(
                this@AdvancedCardRenderer.style.backgroundColorType,
                this@AdvancedCardRenderer.style.backgroundGradientColors,
                this@AdvancedCardRenderer.style.backgroundGradientAngle,
                this@AdvancedCardRenderer.style.backgroundGradientOffCenterX,
                this@AdvancedCardRenderer.style.backgroundGradientOffCenterY,
                size,
                backgroundRadii(size),
                stroke = false
            )
            if (shader != null) alpha = 255
        }
        canvas.drawPath(path, paint)
    }

    private fun drawStroke(canvas: android.graphics.Canvas, size: Size) {
        if (!canDrawStroke()) return

        val width = strokeWidth
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = this@AdvancedCardRenderer.style.strokeColor.toArgb()
            alpha = alphaToByte(this@AdvancedCardRenderer.style.strokeAlpha)
            shader = createShader(
                this@AdvancedCardRenderer.style.strokeColorType,
                this@AdvancedCardRenderer.style.strokeGradientColors,
                this@AdvancedCardRenderer.style.strokeGradientAngle,
                this@AdvancedCardRenderer.style.strokeGradientOffCenterX,
                this@AdvancedCardRenderer.style.strokeGradientOffCenterY,
                size,
                backgroundRadii(size),
                stroke = true
            )
            if (shader != null) alpha = 255
        }

        if (style.strokeType == CardStrokeType.Dash) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = width
            paint.strokeCap = when (style.strokeCapType) {
                CardStrokeCap.Butt -> Paint.Cap.BUTT
                CardStrokeCap.Square -> Paint.Cap.SQUARE
                CardStrokeCap.Round -> Paint.Cap.ROUND
            }
            paint.pathEffect = DashPathEffect(
                floatArrayOf(
                    with(density) { style.strokeDashSize.toPx().coerceAtLeast(0f) },
                    with(density) { style.strokeGapSize.toPx().coerceAtLeast(0f) }
                ),
                0f
            )
            val pathRadii = cardCornerRadii(style, actualWidth(size), actualHeight(size), density, width / 2f)
            canvas.drawPath(
                roundRectPath(size.width, size.height, area + width / 2f, pathRadii),
                paint
            )
        } else {
            paint.style = Paint.Style.FILL
            val mask = Path().apply {
                fillType = Path.FillType.EVEN_ODD
                addRoundRect(
                    rect(size.width, size.height, area),
                    backgroundRadii(size),
                    Path.Direction.CW
                )
                addRoundRect(
                    rect(size.width, size.height, area + width),
                    cardCornerRadii(style, actualWidth(size), actualHeight(size), density, width),
                    Path.Direction.CW
                )
            }
            canvas.drawPath(mask, paint)
        }
    }

    private fun drawShadows(canvas: android.graphics.Canvas, size: Size) {
        if (!canDrawBackground() && !canDrawStroke()) return
        if (area > 0f) {
            listOf(style.shadowOuter.first, style.shadowOuter.second).forEach { shadow ->
                drawOuterShadow(canvas, size, shadow)
            }
        }
        listOf(style.shadowInner.first, style.shadowInner.second).forEach { shadow ->
            drawInnerShadow(canvas, size, shadow)
        }
    }

    private fun drawOuterShadow(canvas: android.graphics.Canvas, size: Size, shadow: CardShadowStyle) {
        val blurDp = shadow.blur
        if (blurDp <= 0.dp) return
        val blur = with(density) { blurDp.toPx().coerceAtLeast(0f) }
        val backgroundPath = roundRectPath(size.width, size.height, area, backgroundRadii(size))
        val mask = Path().apply {
            fillType = Path.FillType.EVEN_ODD
            addRect(RectF(0f, 0f, size.width, size.height), Path.Direction.CW)
            addRoundRect(
                rect(size.width, size.height, area - OUTER_SHADOW_MASK_ERROR),
                backgroundRadii(size),
                Path.Direction.CW
            )
        }
        val paint = shadowPaint(shadow, blur, outer = true)
        val save = canvas.save()
        canvas.clipPath(mask)
        canvas.drawPath(backgroundPath, paint)
        canvas.restoreToCount(save)
    }

    private fun drawInnerShadow(canvas: android.graphics.Canvas, size: Size, shadow: CardShadowStyle) {
        val blurDp = shadow.blur
        if (blurDp <= 0.dp) return
        val blur = with(density) { blurDp.toPx().coerceAtLeast(0f) }
        val expandedBy = -blur * 4f
        val innerInset = area + effectiveStrokeWidth() + expandedBy
        val baseRadius = baseCornerRadius(style, actualWidth(size), actualHeight(size), density)
        val externalRadii = specificCornerRadii(style, baseRadius, effectiveStrokeWidth() + expandedBy, density)
        val strokeMaskRadii = cardCornerRadii(style, actualWidth(size), actualHeight(size), density, effectiveStrokeWidth())
        val path = Path().apply {
            fillType = Path.FillType.EVEN_ODD
            addRoundRect(rect(size.width, size.height, innerInset), externalRadii, Path.Direction.CW)
            addRoundRect(
                rect(size.width, size.height, area + effectiveStrokeWidth()),
                strokeMaskRadii,
                Path.Direction.CW
            )
        }
        val clip = roundRectPath(
            size.width,
            size.height,
            area + effectiveStrokeWidth(),
            strokeMaskRadii
        )
        val save = canvas.save()
        canvas.clipPath(clip)
        canvas.drawPath(path, shadowPaint(shadow, blur, outer = false))
        canvas.restoreToCount(save)
    }

    private fun shadowPaint(shadow: CardShadowStyle, blur: Float, outer: Boolean): Paint {
        val angle = normalizedAngle(shadow.angle)
        val distance = if (shadow.distance.value == -1f) {
            -1f
        } else {
            with(density) { shadow.distance.toPx() }
        }
        val dx = distance * sin(Math.toRadians(-angle.toDouble())).toFloat()
        val dy = distance * cos(Math.toRadians(-angle.toDouble())).toFloat()
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (outer) android.graphics.Color.rgb(128, 128, 128) else android.graphics.Color.WHITE
            setShadowLayer(blur, dx, dy, withAlpha(shadow.color.toArgb(), shadow.alpha))
        }
    }

    private fun createShader(
        type: CardColorType,
        colors: List<Color>,
        angle: Float,
        offCenterX: Float,
        offCenterY: Float,
        size: Size,
        radii: FloatArray,
        stroke: Boolean
    ): Shader? {
        if (type == CardColorType.Solid || (stroke && type == CardColorType.RadialGradient)) return null
        val stops = gradientColors(colors)
        val argbColors = stops.map { withAlpha(it.toArgb(), if (stroke) style.strokeAlpha else style.backgroundAlpha) }.toIntArray()
        val xOffset = offCenterX.coerceIn(-1f, 1f)
        val yOffset = offCenterY.coerceIn(-1f, 1f)
        val centerX = size.width / 2f + xOffset * (size.width / 2f)
        val centerY = size.height / 2f + yOffset * (size.height / 2f)

        return when (type) {
            CardColorType.Solid -> null
            CardColorType.LinearGradient -> {
                val start = linearGradientStartPoint(angle, size, radii)
                val end = linearGradientStartPoint(angle + 180f, size, radii)
                LinearGradient(start.first, start.second, end.first, end.second, argbColors, null, Shader.TileMode.CLAMP)
            }
            CardColorType.RadialGradient -> {
                val width = actualWidth(size)
                val height = actualHeight(size)
                val offsetDiameter = sqrt(xOffset.pow(2) + yOffset.pow(2))
                val halfDiameter = sqrt(width.pow(2) + height.pow(2)) / 2f
                RadialGradient(
                    centerX,
                    centerY,
                    (halfDiameter + offsetDiameter * halfDiameter).coerceAtLeast(0.001f),
                    argbColors,
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            CardColorType.SweepGradient -> {
                val gradient = SweepGradient(centerX, centerY, argbColors, null)
                val matrix = Matrix().apply { postRotate(normalizedAngle(angle) - 90f, centerX, centerY) }
                gradient.setLocalMatrix(matrix)
                gradient
            }
        }
    }

    private fun gradientColors(colors: List<Color>): List<Color> = when {
        colors.isEmpty() -> listOf(DEFAULT_STROKE_COLOR, DEFAULT_STROKE_COLOR)
        colors.size == 1 -> listOf(colors.single(), colors.single())
        else -> colors
    }

    private fun linearGradientStartPoint(angle: Float, size: Size, radii: FloatArray): Pair<Float, Float> {
        val width = actualWidth(size)
        val height = actualHeight(size)
        val halfWidth = width / 2f
        val halfHeight = height / 2f
        val halfDiameter = sqrt(width.pow(2) + height.pow(2)) / 2f
        val dx = getDx(halfDiameter, angle)
        val dy = getDy(halfDiameter, angle)
        var x = halfWidth + boundaryCheck(dx, halfWidth)
        var y = halfHeight + boundaryCheck(-dy, halfHeight)
        val topLeft = radii[0]
        val topRight = radii[2]
        val bottomRight = radii[4]
        val bottomLeft = radii[6]

        when {
            x >= width - topRight && y <= topRight -> {
                val cornerAngle = cornerCircularAngle(x - (width - topRight), y, topRight)
                x = width - topRight + getDx(topRight, cornerAngle)
                y = topRight - getDy(topRight, cornerAngle)
            }
            x >= width - bottomRight && y >= height - bottomRight -> {
                val cornerAngle = cornerCircularAngle(width - x, y - (height - bottomRight), bottomRight) + 90f
                x = width - bottomRight + getDx(bottomRight, cornerAngle)
                y = height - bottomRight - getDy(bottomRight, cornerAngle)
            }
            x <= bottomLeft && y >= height - bottomLeft -> {
                val cornerAngle = cornerCircularAngle(bottomLeft - x, height - y, bottomLeft) + 180f
                x = bottomLeft + getDx(bottomLeft, cornerAngle)
                y = height - bottomLeft - getDy(bottomLeft, cornerAngle)
            }
            x <= topLeft && y <= topLeft -> {
                val cornerAngle = cornerCircularAngle(x, topLeft - y, topLeft) + 270f
                x = topLeft + getDx(topLeft, cornerAngle)
                y = topLeft - getDy(topLeft, cornerAngle)
            }
        }
        return x + area to y + area
    }

    private fun backgroundRadii(size: Size): FloatArray =
        cardCornerRadii(style, actualWidth(size), actualHeight(size), density, 0f)

    private fun actualWidth(size: Size): Float = size.width - 2f * area
    private fun actualHeight(size: Size): Float = size.height - 2f * area

    private fun effectiveStrokeWidth(): Float = if (canDrawStroke()) strokeWidth else 0f
    private fun canDrawBackground(): Boolean =
        style.backgroundType == CardBackgroundType.Fill || style.backgroundType == CardBackgroundType.FillStroke

    private fun canDrawStroke(): Boolean =
        style.backgroundType == CardBackgroundType.Stroke || style.backgroundType == CardBackgroundType.FillStroke

    private fun roundRectPath(width: Float, height: Float, inset: Float, radii: FloatArray): Path = Path().apply {
        addRoundRect(rect(width, height, inset), radii, Path.Direction.CW)
    }

    private fun rect(width: Float, height: Float, inset: Float): RectF =
        RectF(inset, inset, width - inset, height - inset)

    private fun getDx(radius: Float, angle: Float): Float =
        (radius * sin(Math.toRadians(angle.toDouble()))).toFloat()

    private fun getDy(radius: Float, angle: Float): Float =
        (radius * cos(Math.toRadians(angle.toDouble()))).toFloat()

    private fun boundaryCheck(value: Float, boundary: Float): Float {
        if (value == 0f || boundary <= 0f) return 0f
        return value.coerceIn(-boundary, boundary)
    }

    private fun cornerCircularAngle(x: Float, y: Float, radius: Float): Float {
        if (radius == 0f) return 0f
        return ((abs(x) + abs(y)) / (2f * abs(radius))) * 90f
    }

    private companion object {
        const val OUTER_SHADOW_MASK_ERROR = 0.5f
        val DEFAULT_STROKE_COLOR = Color(0xFF808080)
    }
}

private fun cardCornerRadii(
    style: AdvancedCardStyle,
    width: Float,
    height: Float,
    density: Density,
    inset: Float
): FloatArray {
    val base = baseCornerRadius(style, width, height, density)
    return specificCornerRadii(style, base, inset, density)
}

private fun baseCornerRadius(style: AdvancedCardStyle, width: Float, height: Float, density: Density): Float = when (style.cornerType) {
    CardCornerType.Custom -> style.cornerRadius?.let { with(density) { it.toPx() }.coerceAtLeast(0f) } ?: 0f
    CardCornerType.Rectangular -> 0f
    CardCornerType.Circular -> min(width, height) / 2f
    CardCornerType.Third -> min(width, height) / 3f
    CardCornerType.Quarter -> min(width, height) / 4f
}

private fun specificCornerRadii(
    style: AdvancedCardStyle,
    base: Float,
    inset: Float,
    density: Density
): FloatArray {
    fun adjusted(value: Dp?): Float {
        val radius = value?.let { with(density) { it.toPx() } } ?: base
        return (radius - inset).coerceAtLeast(0f)
    }
    return floatArrayOf(
        adjusted(style.cornerRadiusTopLeft), adjusted(style.cornerRadiusTopLeft),
        adjusted(style.cornerRadiusTopRight), adjusted(style.cornerRadiusTopRight),
        adjusted(style.cornerRadiusBottomRight), adjusted(style.cornerRadiusBottomRight),
        adjusted(style.cornerRadiusBottomLeft), adjusted(style.cornerRadiusBottomLeft)
    )
}

private fun normalizedAngle(angle: Float): Float = ((angle % 360f) + 360f) % 360f

private fun alphaToByte(alpha: Float): Int = (alpha.coerceIn(0f, 1f) * 255f).toInt()

private fun withAlpha(color: Int, alpha: Float): Int {
    val originalAlpha = android.graphics.Color.alpha(color) / 255f
    return android.graphics.Color.argb(
        alphaToByte(originalAlpha * alpha.coerceIn(0f, 1f)),
        android.graphics.Color.red(color),
        android.graphics.Color.green(color),
        android.graphics.Color.blue(color)
    )
}
