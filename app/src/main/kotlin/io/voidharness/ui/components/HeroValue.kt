package io.voidharness.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.voidharness.ui.theme.M3EShape
import io.voidharness.ui.theme.M3EType
import io.voidharness.ui.theme.VoidTokens.FontSize
import io.voidharness.ui.theme.VoidTokens.Spacing
import io.voidharness.ui.theme.voidColors

/**
 * One hero value per screen: a big tabular numeral with its unit beside it, in the emphasized numeral style.
 * Use for the single thing the screen exists to show (session count, context percent, next-run time).
 */
@Composable
fun HeroValue(
  value: String,
  unit: String? = null,
  style: TextStyle = M3EType.numeralLarge,
  color: Color = voidColors.foreground,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Spacing.s4),
  ) {
    Text(text = value, style = style, color = color)
    if (unit != null) {
      Text(
        text = unit,
        color = voidColors.foregroundMuted,
        fontSize = FontSize.sm,
        modifier = Modifier.padding(top = 4.dp),
      )
    }
  }
}

/**
 * A tonal container card: shape-xl rounded rectangle on primary/secondary/tertiary-container, with the matching
 * on-* text colour. No dividers, no edge stripes — tone does the separating.
 */
@Composable
fun TonalCard(
  container: Color,
  onContainer: Color,
  shape: androidx.compose.ui.geometry.Shape = RoundedCornerShape(M3EShape.card),
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier.clip(shape).background(container),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.padding(Spacing.s5),
      content = content,
    )
  }
}

/** Convenience tonal card using Void's accent as primary-container. */
@Composable
fun PrimaryTonalCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  val colors = voidColors
  TonalCard(container = colors.accent, onContainer = colors.accentForeground, modifier = modifier, content = content)
}
