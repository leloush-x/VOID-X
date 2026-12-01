package io.voidharness.ui.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Shape
import io.voidharness.ui.theme.M3EShape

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
