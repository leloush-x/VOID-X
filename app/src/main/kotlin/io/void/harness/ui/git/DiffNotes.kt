package io.void.harness.ui.git

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import io.void.harness.R
import io.void.harness.ui.components.LucideIcon
import io.void.harness.ui.files.Spinner
import io.void.harness.ui.theme.VoidTokens
import io.void.harness.ui.theme.voidColors

/** A note in place of a diff, centred: a spinner first while [loading], then [text] if any. */
@Composable
internal fun DiffNote(text: String?, modifier: Modifier = Modifier, loading: Boolean = false) {
  val colors = voidColors
  Column(
    modifier = modifier.fillMaxSize().padding(VoidTokens.Spacing.s24),
    verticalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s8, Alignment.CenterVertically),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    if (loading) Spinner(VoidTokens.IconSize.md, contentDescription = null)
    if (text != null) {
      Text(
        text = text,
        color = colors.foregroundMuted,
        fontSize = VoidTokens.FontSize.base,
        textAlign = TextAlign.Center,
      )
    }
  }
}

/** Paseo's state for a diff too large to send: a file warning over the title and how to narrow it. */
@Composable
internal fun DiffTooLarge(modifier: Modifier = Modifier) {
  val colors = voidColors
  Column(
    modifier = modifier.fillMaxSize().padding(
      horizontal = VoidTokens.Spacing.s24,
      vertical = VoidTokens.Spacing.s48,
    ),
    verticalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s12),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    LucideIcon(
      icon = R.drawable.ic_lucide_file_warning,
      contentDescription = null,
      size = VoidTokens.IconSize.lg,
      tint = colors.foregroundMuted,
    )
    Column(
      verticalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s4),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(R.string.git_diff_too_large_title),
        color = colors.foreground,
        fontSize = VoidTokens.FontSize.base,
        textAlign = TextAlign.Center,
      )
      Text(
        text = stringResource(R.string.git_diff_too_large_description),
        color = colors.foregroundMuted,
        fontSize = VoidTokens.FontSize.sm,
        textAlign = TextAlign.Center,
      )
    }
  }
}
