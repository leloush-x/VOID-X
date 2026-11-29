package io.void.harness.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import io.void.harness.ui.theme.VoidTokens
import io.void.harness.ui.theme.voidColors

/** A pot and [text] in a pill, pinned over other content while something loads. */
@Composable
internal fun LoadingPill(text: String, modifier: Modifier = Modifier) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(VoidTokens.Radius.xxl))
      .background(voidColors.surface2)
      .padding(horizontal = VoidTokens.Spacing.s12, vertical = VoidTokens.Spacing.s8),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s8),
  ) {
    SimmeringPot(size = VoidTokens.IconSize.sm)
    Text(text = text, color = voidColors.foregroundMuted, fontSize = VoidTokens.FontSize.meta)
  }
}
