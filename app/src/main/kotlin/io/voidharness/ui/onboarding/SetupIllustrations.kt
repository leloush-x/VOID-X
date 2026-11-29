package io.voidharness.ui.onboarding

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import io.voidharness.R
import io.voidharness.ui.components.LucideIcon
import io.voidharness.ui.theme.VoidTokens
import io.voidharness.ui.theme.voidColors

/** A step's icon on a rounded tile; it turns into an accent check once the step is [done]. */
@Composable
internal fun IconTile(@DrawableRes icon: Int, done: Boolean, modifier: Modifier = Modifier) {
  val colors = voidColors
  val shape = RoundedCornerShape(VoidTokens.Radius.xxl + VoidTokens.Spacing.s8)
  val tile = modifier.size(TILE_SIZE)
    .background(if (done) colors.accent else colors.surface1, shape)
  Box(
    modifier = if (done) tile else tile.border(1.dp, colors.border, shape),
    contentAlignment = Alignment.Center,
  ) {
    LucideIcon(
      icon = if (done) R.drawable.ic_lucide_check else icon,
      contentDescription = if (done) stringResource(R.string.onboarding_status_done) else null,
      size = ICON_SIZE,
      tint = if (done) colors.accentForeground else colors.foreground,
    )
  }
}

/** The VOID mark on a black tile with a soft accent halo: the welcome and closing pages' illustration. */
@Composable
internal fun VoidBrandMark(modifier: Modifier = Modifier) {
  val colors = voidColors
  val shape = RoundedCornerShape(VoidTokens.Radius.xxl + VoidTokens.Spacing.s8)
  Box(modifier = modifier.size(BRAND_SIZE), contentAlignment = Alignment.Center) {
    // Tonal halo behind the tile instead of a heavy drop shadow.
    Box(Modifier.fillMaxSize().background(colors.accent.copy(alpha = HALO_ALPHA), shape))
    Box(
      modifier = Modifier
        .size(BRAND_TILE_SIZE)
        .shadow(
          BRAND_ELEVATION,
          shape,
          ambientColor = colors.accent.copy(alpha = SHADOW_ALPHA),
          spotColor = colors.accent.copy(alpha = SHADOW_ALPHA),
        )
        .background(BRAND_BLACK, shape)
        .border(1.dp, colors.accent.copy(alpha = TILE_BORDER_ALPHA), shape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        painter = painterResource(R.drawable.ic_void_foreground),
        contentDescription = null,
        tint = Color.Unspecified,
        modifier = Modifier.size(BRAND_MARK_SIZE),
      )
    }
  }
}

/** Where onboarding is: one rounded segment per step, the current one wider, finished ones in accent. */
@Composable
internal fun ProgressTrack(done: List<Boolean>, current: Int, modifier: Modifier = Modifier) {
  val colors = voidColors
  val description = stringResource(R.string.onboarding_progress, current + 1, done.size)
  Row(
    modifier = modifier.clearAndSetSemantics { contentDescription = description },
    horizontalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s4),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    done.forEachIndexed { index, isDone ->
      val width = if (index == current) SEGMENT_CURRENT_WIDTH else SEGMENT_WIDTH
      val color = when {
        index == current -> colors.accent
        isDone -> colors.accent.copy(alpha = DONE_SEGMENT_ALPHA)
        else -> colors.surface3
      }
      Box(Modifier.size(width, SEGMENT_HEIGHT).background(color, RoundedCornerShape(percent = 50)))
    }
    Text(
      text = stringResource(R.string.onboarding_step_count, current + 1, done.size),
      color = colors.foregroundMuted,
      fontSize = VoidTokens.FontSize.sm,
      modifier = Modifier.padding(start = VoidTokens.Spacing.s2),
    )
  }
}

private val TILE_SIZE = 88.dp
private val ICON_SIZE = 40.dp
private val BRAND_SIZE = 112.dp
private val BRAND_TILE_SIZE = 84.dp
private val BRAND_MARK_SIZE = 64.dp
private val BRAND_ELEVATION = 20.dp
private val BRAND_BLACK = Color(0xFF000000)
private const val HALO_ALPHA = 0.12f
private const val SHADOW_ALPHA = 0.3f
private const val TILE_BORDER_ALPHA = 0.35f
private val SEGMENT_WIDTH = 12.dp
private val SEGMENT_CURRENT_WIDTH = 28.dp
private val SEGMENT_HEIGHT = 4.dp
private const val DONE_SEGMENT_ALPHA = 0.6f
