package io.voidharness.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.voidharness.ui.subagents.rememberReduceMotion
import io.voidharness.ui.theme.voidColors
import kotlin.math.cos
import kotlin.math.sin

private const val ARC_SWEEP = 152f

/** One ring's fixed geometry and free-running phase; its bead rides at the bright arc's leading tip. */
private data class Orbit(
  val radius: Float,
  val squash: Float,
  val tilt: Float,
  val periodMs: Int,
  val phase: Float,
  val frozenAngle: Float,
  val color: Color,
  val alpha: Float,
)

/**
 * The ᴠᴏɪᴅ mark: a near-black disc circled by four tilted rings whose lit arcs and beads drift at unrelated
 * speeds. Decorative and draw-only; reduce motion or frozen orbs hold one composed frame.
 */
@Composable
fun VoidPlanet(modifier: Modifier = Modifier, size: Dp = 72.dp) {
  val colors = voidColors
  val still = rememberReduceMotion() || LocalOrbsFrozen.current
  val orbits = listOf(
    Orbit(0.94f, 0.42f, -26f, 15_600, 18f, 132f, colors.accent, 0.68f),
    Orbit(0.78f, 0.70f, 34f, 22_400, 164f, 306f, colors.foregroundMuted, 0.52f),
    Orbit(0.60f, 0.56f, -9f, 31_000, 272f, 48f, colors.accent, 0.40f),
    Orbit(0.42f, 0.78f, 57f, 41_000, 96f, 214f, colors.foregroundMuted, 0.34f),
  )
  val transition = rememberInfiniteTransition(label = "void-planet")
  val spins: List<State<Float>> = orbits.map { orbit ->
    transition.animateFloat(
      initialValue = orbit.phase,
      targetValue = orbit.phase + 360f,
      animationSpec = infiniteRepeatable(tween(orbit.periodMs, easing = LinearEasing), RepeatMode.Restart),
      label = "orbit-${orbit.periodMs}",
    )
  }
  Canvas(modifier.size(size)) {
    val unit = this.size.minDimension
    val center = Offset(this.size.width / 2f, this.size.height / 2f)
    drawCircle(color = colors.surface0, radius = unit / 2f, center = center)
    orbits.forEachIndexed { index, orbit ->
      drawOrbit(orbit, if (still) orbit.frozenAngle else spins[index].value, center, unit)
    }
    drawCircle(color = colors.accent, alpha = 0.85f, radius = unit * 0.026f, center = center)
  }
}

/** A faint full ellipse, a brighter travelling arc and its bead, all in the orbit's own tilted plane. */
private fun DrawScope.drawOrbit(orbit: Orbit, angle: Float, center: Offset, unit: Float) {
  val rx = unit / 2f * orbit.radius
  val ry = rx * orbit.squash
  val topLeft = center - Offset(rx, ry)
  val bounds = Size(rx * 2f, ry * 2f)
  rotate(orbit.tilt) {
    drawArc(
      color = orbit.color,
      alpha = orbit.alpha * 0.3f,
      startAngle = 0f,
      sweepAngle = 360f,
      useCenter = false,
      topLeft = topLeft,
      size = bounds,
      style = Stroke(width = unit * 0.026f),
    )
    drawArc(
      color = orbit.color,
      alpha = orbit.alpha,
      startAngle = angle,
      sweepAngle = ARC_SWEEP,
      useCenter = false,
      topLeft = topLeft,
      size = bounds,
      style = Stroke(width = unit * 0.011f),
    )
    val tip = Math.toRadians((angle + ARC_SWEEP).toDouble())
    val bead = center + Offset(cos(tip).toFloat() * rx, sin(tip).toFloat() * ry)
    drawCircle(color = orbit.color, alpha = orbit.alpha, radius = unit * 0.019f, center = bead)
  }
}
