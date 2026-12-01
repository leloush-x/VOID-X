package io.voidharness.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Shape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import io.voidharness.ui.theme.M3EShape
import io.voidharness.ui.theme.VoidTokens.IconSize
import io.voidharness.ui.theme.VoidTokens.Spacing
import io.voidharness.ui.theme.voidColors

/** Shapes carried consistently per entity type (people = cookie9, sessions = circle). Kept as simple corner
 *  shapes so they build against any material3 version; swap in MaterialShapes when 1.4+ is confirmed. */
object M3EShapes {
  val circle: Shape = CircleShape
  val pill: Shape = RoundedCornerShape(M3EShape.full)
  val cookie9: Shape = RoundedCornerShape(M3EShape.full)
  val pebble: Shape = RoundedCornerShape(M3EShape.xl)
  val flower: Shape = RoundedCornerShape(M3EShape.xxl)
  val burst: Shape = RoundedCornerShape(M3EShape.xxl)
  val card: Shape = RoundedCornerShape(M3EShape.card)
}

/**
 * A library-shape avatar: one shape per entity type, kept for the life of the entity. Content is clipped to the
 * shape; pressable avatars wrap this in a 48dp target.
 */
@Composable
fun ShapeAvatar(
  shape: Shape = M3EShapes.circle,
  content: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = IconSize.md,
  background: Color = voidColors.surface2,
) {
  Box(
    modifier = modifier.size(size).clip(shape).background(background),
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}
