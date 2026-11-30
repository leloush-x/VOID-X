package io.voidharness.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.unit.Constraints
import io.voidharness.ui.subagents.rememberReduceMotion
import kotlin.math.roundToInt

private val PaneSwapSpring = spring<Float>(stiffness = 300f, dampingRatio = 0.8f)

/**
 * [content]'s panes side by side, each half as wide: the main pane, then in split screen a divider and the second pane,
 * which [swapped] places on the main pane's side. Only placement changes, so a swap keeps every pane's state and views;
 * the two panes glide past each other on a spring, and jump straight there when Reduce Motion is on.
 */
@Composable
internal fun PaneRow(swapped: Boolean, content: @Composable () -> Unit) {
  val reduceMotion = rememberReduceMotion()
  val progress = remember { Animatable(if (swapped) 1f else 0f) }
  LaunchedEffect(swapped, reduceMotion, progress) {
    val target = if (swapped) 1f else 0f
    if (reduceMotion) progress.snapTo(target) else progress.animateTo(target, PaneSwapSpring)
  }
  Layout(content, Modifier.fillMaxSize(), remember(progress) { paneMeasurePolicy(progress) })
}

/** Measures the panes at their fixed widths once; [progress] only moves their placement between the two sides. */
private fun paneMeasurePolicy(progress: Animatable<Float, AnimationVector1D>): MeasurePolicy =
  MeasurePolicy { measurables, constraints ->
    val width = constraints.maxWidth
    val height = constraints.maxHeight
    val single = measurables.singleOrNull()
    if (single != null) {
      val pane = single.measure(Constraints.fixed(width, height))
      layout(width, height) { pane.placeRelative(0, 0) }
    } else {
      val (main, divider, second) = measurables
      val line = divider.measure(Constraints(maxWidth = width, minHeight = height, maxHeight = height))
      val mainWidth = (width - line.width) / 2
      val secondWidth = width - line.width - mainWidth
      val mainPane = main.measure(Constraints.fixed(mainWidth, height))
      val secondPane = second.measure(Constraints.fixed(secondWidth, height))
      layout(width, height) {
        // Placement-only state read: panes keep their measured sizes and composed views as progress changes.
        val p = progress.value
        mainPane.placeRelative(((secondWidth + line.width) * p).roundToInt(), 0)
        secondPane.placeRelative(((mainWidth + line.width) * (1f - p)).roundToInt(), 0)
        line.placeRelative((mainWidth + (secondWidth - mainWidth) * p).roundToInt(), 0)
      }
    }
  }
