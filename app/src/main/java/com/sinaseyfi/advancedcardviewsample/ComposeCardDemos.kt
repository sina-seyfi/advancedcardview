package com.sinaseyfi.advancedcardviewsample

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sinaseyfi.advancedcardview.compose.AdvancedCard
import com.sinaseyfi.advancedcardview.compose.AdvancedCardStyle
import com.sinaseyfi.advancedcardview.compose.CardBackgroundType
import com.sinaseyfi.advancedcardview.compose.CardColorType
import com.sinaseyfi.advancedcardview.compose.CardCornerType
import com.sinaseyfi.advancedcardview.compose.CardShadowStyle
import com.sinaseyfi.advancedcardview.compose.CardStrokeType
import kotlin.math.atan2
import kotlin.math.sqrt

private val LiftBackground = Color(0xFFEFEFEF)
private val RainbowColors = listOf(
    Color(0xFFFF1A1A), Color(0xFFFF531A), Color(0xFFFF8000), Color(0xFFFFCC33),
    Color(0xFFE6E62E), Color(0xFFB8E62E), Color(0xFF87D936), Color(0xFF67D941),
    Color(0xFF3DCC3D), Color(0xFF29CC52), Color(0xFF21CC7D), Color(0xFF16D9A8),
    Color(0xFF0BD9D9), Color(0xFF0BAFE6), Color(0xFF1885F2), Color(0xFF265CFF),
    Color(0xFF4040FF), Color(0xFF6633FF), Color(0xFF9326FF), Color(0xFFBC18F2),
    Color(0xFFE617E6), Color(0xFFD921AB), Color(0xFFFF1A1A)
)

@Composable
internal fun SomeCardsDemo() {
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF2C2A2E)),
        contentAlignment = Alignment.Center
    ) {
        AdvancedCard(
            style = AdvancedCardStyle(
                backgroundType = CardBackgroundType.FillStroke,
                backgroundColorType = CardColorType.LinearGradient,
                backgroundColor = Color(0xFF2C2A2E),
                backgroundGradientColors = listOf(Color(0xFFA53AC3), Color(0xFF8441AE)),
                backgroundGradientAngle = -80f,
                strokeType = CardStrokeType.Solid,
                strokeColorType = CardColorType.SweepGradient,
                strokeGradientColors = RainbowColors,
                strokeGradientAngle = 180f,
                strokeWidth = 2.dp,
                cornerRadius = 8.dp,
                shadowInner = listOf(
                    CardShadowStyle(
                        blur = 16.dp,
                        alpha = 0.32f,
                        color = Color.Black
                    )
                ),
                shadowOuter = listOf(
                    CardShadowStyle(blur = 4.dp, distance = 2.dp, alpha = 0.24f, color = Color(0xFFA53AC3), angle = 315f),
                    CardShadowStyle(blur = 10.dp, distance = 4.dp, alpha = 0.18f, color = Color(0xFF1DD5D5), angle = 135f),
                    CardShadowStyle(blur = 16.dp, distance = 2.dp, alpha = 0.12f, color = Color(0xFF3838F8), angle = 45f)
                ),
                shadowOuterArea = 20.dp
            ),
            modifier = Modifier.size(width = 240.dp, height = 96.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Compose card", color = Color.White)
            }
        }
    }
}

@Composable
internal fun LiftDemo() {
    var lift by remember { mutableFloatStateOf(0f) }
    val backgroundColor = when {
        lift > 0f -> lerp(LiftBackground, Color.White, lift)
        lift < 0f -> lerp(LiftBackground, Color(0xFFE7E7E7), -lift)
        else -> LiftBackground
    }
    val shadowBlur = kotlin.math.abs(lift) * 16f
    val shadow = when {
        lift > 0f -> CardShadowStyle(blur = shadowBlur.dp, distance = 0.dp, alpha = 0.2f, color = Color.Black)
        lift < 0f -> CardShadowStyle(blur = shadowBlur.dp, distance = 0.dp, alpha = 0.2f, color = Color.Black)
        else -> CardShadowStyle()
    }

    Column(
        modifier = Modifier.fillMaxSize().background(LiftBackground).padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Text("Set Lift Amount", color = Color(0xFF404040), fontSize = 16.sp)
        Spacer(Modifier.height(32.dp))
        AdvancedCard(
            style = AdvancedCardStyle(
                backgroundColor = backgroundColor,
                cornerRadius = 16.dp,
                shadowOuter = if (lift > 0f) listOf(shadow) else emptyList(),
                shadowInner = if (lift < 0f) listOf(shadow) else emptyList(),
                shadowOuterArea = 16.dp
            ),
            modifier = Modifier.size(width = 200.dp, height = 240.dp)
        )
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("-16", color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            Text("0", color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            Text("+16", color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        }
        Slider(value = lift, onValueChange = { lift = it }, valueRange = -1f..1f)
        Spacer(Modifier.height(96.dp))
    }
}

@Composable
internal fun RainbowDemo() {
    var targetAngle by remember { mutableFloatStateOf(0f) }
    val angle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = tween(durationMillis = 5_000, easing = FastOutSlowInEasing),
        label = "rainbowGradientAngle"
    )

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAFAFA)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Text("Click to Make Rotation", color = Color(0xFF404040), fontSize = 16.sp)
        Spacer(Modifier.height(32.dp))
        AdvancedCard(
            style = AdvancedCardStyle(
                backgroundType = CardBackgroundType.Stroke,
                strokeType = CardStrokeType.Solid,
                strokeColorType = CardColorType.SweepGradient,
                strokeGradientColors = RainbowColors,
                strokeGradientAngle = angle,
                strokeWidth = 2.dp,
                cornerRadiusTopLeft = 48.dp,
                cornerRadiusTopRight = 24.dp,
                cornerRadiusBottomRight = 48.dp,
                cornerRadiusBottomLeft = 24.dp,
                shadowOuterArea = 8.dp
            ),
            modifier = Modifier.size(128.dp)
        )
        Spacer(Modifier.height(32.dp))
        Button(onClick = { targetAngle += 360f }) {
            Text("Rotate")
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
internal fun HoleDemo() {
    var containerSize by remember { androidx.compose.runtime.mutableStateOf(IntSize.Zero) }
    var shadowDistance by remember { mutableFloatStateOf(0f) }
    var shadowAngle by remember { mutableFloatStateOf(0f) }
    val updateShadow: (Offset) -> Unit = { position ->
        val centerX = containerSize.width / 2f
        val centerY = containerSize.height / 2f
        val dx = position.x - centerX
        val dy = position.y - centerY
        val halfDiameter = sqrt(centerX * centerX + centerY * centerY)
        val distance = sqrt(dx * dx + dy * dy)
        shadowDistance = if (halfDiameter == 0f) 0f else (distance / halfDiameter * 16f).coerceIn(0f, 16f)
        shadowAngle = if (distance == 0f) 0f else Math.toDegrees(atan2(-dx.toDouble(), dy.toDouble())).toFloat()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
            .onSizeChanged { containerSize = it }
            .pointerInput(containerSize) {
                detectDragGestures(
                    onDragStart = updateShadow,
                    onDragEnd = {
                        shadowDistance = 0f
                        shadowAngle = 0f
                    },
                    onDragCancel = {
                        shadowDistance = 0f
                        shadowAngle = 0f
                    },
                    onDrag = { change, _ ->
                        updateShadow(change.position)
                        change.consume()
                    }
                )
            }
    ) {
        Text(
            "Drag around the hole",
            modifier = Modifier.fillMaxWidth().padding(top = 120.dp),
            textAlign = TextAlign.Center,
            color = Color(0xFF404040),
            fontSize = 16.sp
        )
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AdvancedCard(
                style = AdvancedCardStyle(
                    backgroundColor = LiftBackground,
                    cornerType = CardCornerType.Circular,
                    shadowInner = listOf(
                        CardShadowStyle(
                            blur = 16.dp,
                            distance = shadowDistance.dp,
                            alpha = 0.16f,
                            color = Color.Black,
                            angle = shadowAngle
                        )
                    )
                ),
                modifier = Modifier.size(128.dp)
            )
        }
    }
}

@Composable
internal fun CalculatorDemo() {
    Row(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF0F5F7)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth().padding(32.dp),
        ) {
            items(16) { position ->
                val column = position % 4 + 1
                val row = position / 4 + 1
                val isEquals = row == 4 && column == 3
                val textColor = when {
                    column == 4 -> Color(0xFFD51B1B)
                    isEquals -> Color(0xFF2C4EB3)
                    else -> Color(0xFF404040)
                }
                val shadowColor = if (column == 4) Color(0xFFD51B1B) else Color(0xFF2C4EB3)
                AdvancedCard(
                    style = AdvancedCardStyle(
                        backgroundColor = Color(0xFFF0F5F7),
                        cornerType = CardCornerType.Circular,
                        shadowOuter = listOf(
                            CardShadowStyle(
                                blur = 12.dp,
                                distance = 9.dp,
                                alpha = 0.08f,
                                color = shadowColor,
                                angle = -45f
                            ),
                            CardShadowStyle(
                                blur = 12.dp,
                                distance = 9.dp,
                                alpha = 1f,
                                color = Color.White,
                                angle = 135f
                            )
                        ),
                        shadowOuterArea = 12.dp
                    ),
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(calculatorLabel(position), color = textColor, fontSize = 22.sp)
                    }
                }
            }
        }
    }
}

private fun calculatorLabel(position: Int): String {
    val column = position % 4 + 1
    val row = position / 4 + 1
    if (column == 4) return listOf("+", "-", "x", "/")[row - 1]
    if (row == 4) return listOf(".", "0", "=")[column - 1]
    return ((row - 1) * 3 + column).toString()
}
