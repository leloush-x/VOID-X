package io.void.harness.ui.subagents

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import io.void.harness.ui.theme.VoidTokens
import io.void.harness.ui.theme.voidColors

/** One short label for a run, ellipsized in a narrow capsule: its agent name, or its task when unnamed. */
@Composable
internal fun SubagentText(label: String, modifier: Modifier = Modifier) {
  Text(
    text = label,
    modifier = modifier,
    color = voidColors.foreground,
    fontSize = VoidTokens.FontSize.sm,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

/** The small, muted activity word beside a capsule's name: Thinking, Working, Waiting, Done or Failed. */
@Composable
internal fun SubagentStatusText(label: String, modifier: Modifier = Modifier) {
  Text(
    text = label,
    modifier = modifier,
    color = voidColors.foregroundMuted,
    fontSize = VoidTokens.FontSize.sm,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}
