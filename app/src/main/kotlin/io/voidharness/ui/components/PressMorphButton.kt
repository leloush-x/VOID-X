package io.voidharness.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.voidharness.ui.theme.ExpressiveHaptic
import io.voidharness.ui.theme.M3EShape
import io.voidharness.ui.theme.M3ESpring
import io.voidharness.ui.theme.expressiveHaptic
import io.voidharness.ui.theme.rememberReducedMotion
import io.voidharness.ui.theme.voidColors

/**
 * A pill button whose corners tighten when pressed and spring back on release (M3E press morph). The visible pill
 * sits inside a 48dp touch target; haptics fire on tap. Pass [content] (icon or text) sized smaller than the target.
 */
@Composable
fun PressMorphButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable () -> Unit,
  size: Dp = 28.dp,
  background: androidx.compose.ui.graphics.Color = voidColors.surface2,
  borderColor: androidx.compose.ui.graphics.Color? = null,
  interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
  val colors = voidColors
  val pressed by collectIsPressedAsState(interactionSource = interactionSource, initial = false)
  val reducedMotion = rememberReducedMotion()
  val targetRadius = if (pressed) M3EShape.md else M3EShape.full
  val animatedRadius = animateDpAsState(
    targetValue = targetRadius,
    animationSpec = if (reducedMotion) tween(durationMillis = 0) else M3ESpring.defaultSpatial,
    label = "pressMorph",
  ).value
  val view = LocalView.current
  LaunchedEffect(pressed) {
    if (pressed && enabled) {
      view.expressiveHaptic(ExpressiveHaptic.Tap)
    }
  }
  Box(
    modifier =
      modifier
        .size(48.dp)
        .clickable(interactionSource = interactionSource, onClick = onClick, enabled = enabled)
        .alpha(if (enabled) 1f else 0.5f),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier
          .size(size)
          .clip(RoundedCornerShape(animatedRadius))
          .background(background)
          .then(
            if (borderColor != null) {
              Modifier.border(1.dp, borderColor, RoundedCornerShape(M3EShape.full))
            } else {
              Modifier
            },
          ),
      contentAlignment = Alignment.Center,
    ) {
      content()
    }
  }
}
