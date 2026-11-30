package io.voidharness.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.voidharness.ui.subagents.rememberReduceMotion
import io.voidharness.ui.theme.VoidTokens
import io.voidharness.ui.theme.voidColors
import kotlin.math.cos
import kotlin.math.sin

private const val SPIN_MS = 900
private const val BREATH_MS = 1_200
private const val ARC_SWEEP = 300f

/**
 * The VOID loading mark: a hollow accent ring with a bead at its leading tip, breathing gently as it turns. One Canvas,
 * draw-only animation, colours from the current palette. Pass [contentDescription] only where no nearby text already
 * names the state; the ring is silent by default so paired labels are not announced twice.
 */
@Composable
fun VoidRing(
  modifier: Modifier = Modifier,
  size: Dp = VoidTokens.IconSize.md,
  tint: Color = voidColors.foregroundMuted,
  contentDescription: String? = null,
) {
  val reduceMotion = rememberReduceMotion()
  val transition = rememberInfiniteTransition(label = "void-ring")
  val spin = transition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(tween(SPIN_MS, easing = LinearEasing), RepeatMode.Restart),
    label = "spin",
  )
  val breath = transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(BREATH_MS, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    label = "breath",
  )
  val still = reduceMotion || LocalOrbsFrozen.current
  val description = contentDescription
  val described = modifier.size(size).then(
    if (description != null) Modifier.semantics { this.contentDescription = description } else Modifier,
  )
  Canvas(described) {
    val beat = if (still) 1f else breath.value
    val diameter = this.size.minDimension * (0.88f + 0.12f * beat)
    val stroke = diameter * 0.11f
    val radius = (diameter - stroke) / 2f
    val center = Offset(this.size.width / 2f, this.size.height / 2f)
    val alpha = 0.7f + 0.3f * beat
    val angle = if (still) -90f else spin.value
    drawArc(
      color = tint,
      alpha = alpha,
      startAngle = angle,
      sweepAngle = ARC_SWEEP,
      useCenter = false,
      topLeft = center - Offset(radius, radius),
      size = Size(radius * 2f, radius * 2f),
      style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
    val tip = Math.toRadians((angle + ARC_SWEEP).toDouble())
    val bead = center + Offset(cos(tip).toFloat() * radius, sin(tip).toFloat() * radius)
    drawCircle(color = tint, alpha = alpha, radius = stroke * 0.55f, center = bead)
  }
}
