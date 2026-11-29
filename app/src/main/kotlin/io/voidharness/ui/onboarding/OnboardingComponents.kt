package io.voidharness.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.voidharness.R
import io.voidharness.ui.components.LucideIcon
import io.voidharness.ui.components.SimmeringPot
import io.voidharness.ui.theme.VoidTokens
import io.voidharness.ui.theme.voidColors

/** A settings-style page: [header] over a scrolling, width-capped column of step cards. */
@Composable
internal fun SetupPage(header: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit) {
  Column(modifier = Modifier.fillMaxSize().background(voidColors.surface0)) {
    header()
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(VoidTokens.Spacing.s16),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = VoidTokens.contentMaxWidth).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s12),
        content = content,
      )
    }
  }
}

/** [spec] as a numbered card: tonal surface, status-tinted border, status badge and title over its content. */
@Composable
internal fun StepCard(spec: StepSpec, number: Int, modifier: Modifier = Modifier) {
  val colors = voidColors
  val shape = RoundedCornerShape(VoidTokens.Radius.xl)
  val statusBorder = when (spec.status) {
    StepStatus.Running -> colors.accent
    StepStatus.Failed -> colors.destructive
    StepStatus.Done, StepStatus.Pending -> colors.border
  }
  val emphasized = spec.status == StepStatus.Running || spec.status == StepStatus.Failed
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(colors.surface1, shape)
        .border(if (emphasized) 2.dp else 1.dp, statusBorder, shape)
        .padding(VoidTokens.Spacing.s16),
    verticalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s8),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s12),
    ) {
      StatusBadge(number, spec.status)
      Text(
        text = spec.title,
        modifier = Modifier.weight(1f),
        color = colors.foreground,
        fontSize = VoidTokens.FontSize.base,
        fontWeight = FontWeight.SemiBold,
        lineHeight = CARD_TITLE_LINE_HEIGHT,
      )
      requirementLabel(spec.step.requirement)?.let {
        Text(text = it, color = colors.foregroundMuted, fontSize = VoidTokens.FontSize.sm)
      }
    }
    StepText(spec.body)
    spec.error?.let { StepText(it, color = colors.destructive) }
    spec.waiting?.let { WaitingRow(it) }
    spec.extra?.invoke()
    spec.note?.let { StepText(it) }
    if (spec.buttons.isNotEmpty()) {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s8),
        verticalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s8),
      ) {
        spec.buttons.forEachIndexed { index, button ->
          // Once a step is done its buttons only redo it, so none of them is the main action any more.
          if (index == 0 && spec.status != StepStatus.Done) {
            PrimaryButton(button.label, button.onClick, enabled = button.enabled, pill = true)
          } else {
            SecondaryButton(button.label, button.onClick, enabled = button.enabled, pill = true)
          }
        }
      }
    }
  }
}

/** "Recommended"; null for required and optional steps. An optional step says so with its Skip for now button. */
@Composable
internal fun requirementLabel(requirement: Requirement): String? = when (requirement) {
  Requirement.Recommended -> stringResource(R.string.onboarding_recommended)
  Requirement.Required, Requirement.Optional -> null
}

@Composable
private fun StatusBadge(number: Int, status: StepStatus) {
  val colors = voidColors
  val container = when (status) {
    StepStatus.Done, StepStatus.Running -> colors.accent
    StepStatus.Failed -> colors.destructive
    StepStatus.Pending -> colors.surface2
  }
  val content = if (status == StepStatus.Pending) colors.foregroundMuted else colors.accentForeground
  Box(
    modifier = Modifier.size(BADGE_SIZE).background(container, CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    when (status) {
      StepStatus.Done -> LucideIcon(
        icon = R.drawable.ic_lucide_check,
        contentDescription = stringResource(R.string.onboarding_status_done),
        tint = content,
      )

      StepStatus.Running -> SimmeringPot(size = VoidTokens.IconSize.md, tint = content)

      StepStatus.Failed -> LucideIcon(
        icon = R.drawable.ic_lucide_circle_alert,
        contentDescription = stringResource(R.string.onboarding_status_failed),
        tint = content,
      )

      StepStatus.Pending -> Text(text = number.toString(), color = content, fontSize = VoidTokens.FontSize.sm)
    }
  }
}

/** The muted explanation under a step title, or an error in destructive. */
@Composable
internal fun StepText(text: String, modifier: Modifier = Modifier, color: Color = voidColors.foregroundMuted) {
  Text(
    text = text,
    modifier = modifier,
    color = color,
    fontSize = VoidTokens.FontSize.meta,
    lineHeight = STEP_TEXT_LINE_HEIGHT,
  )
}

/** A simmering pot beside what ᴠᴏɪᴅ x is waiting for. */
@Composable
internal fun WaitingRow(text: String, modifier: Modifier = Modifier) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s8),
  ) {
    SimmeringPot(size = VoidTokens.IconSize.lg, tint = voidColors.foreground)
    Text(text = text, color = voidColors.foreground, fontSize = VoidTokens.FontSize.meta)
  }
}

@Composable
internal fun PrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  pill: Boolean = false,
) {
  val colors = voidColors
  Button(
    onClick = onClick,
    modifier = modifier.heightIn(min = if (pill) 48.dp else 36.dp),
    enabled = enabled,
    shape = if (pill) RoundedCornerShape(percent = 50) else RoundedCornerShape(VoidTokens.Radius.md),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = colors.accent,
        contentColor = colors.accentForeground,
        disabledContainerColor = colors.surface2,
        disabledContentColor = colors.foregroundExtraMuted,
      ),
    contentPadding = ButtonPadding,
  ) {
    Text(text = text, fontSize = VoidTokens.FontSize.base)
  }
}

@Composable
internal fun SecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  pill: Boolean = false,
) {
  val colors = voidColors
  OutlinedButton(
    onClick = onClick,
    modifier = modifier.heightIn(min = if (pill) 48.dp else 36.dp),
    enabled = enabled,
    shape = if (pill) RoundedCornerShape(percent = 50) else RoundedCornerShape(VoidTokens.Radius.md),
    border = BorderStroke(1.dp, colors.borderAccent),
    colors =
      ButtonDefaults.outlinedButtonColors(
        contentColor = colors.foreground,
        disabledContentColor = colors.foregroundExtraMuted,
      ),
    contentPadding = ButtonPadding,
  ) {
    Text(text = text, fontSize = VoidTokens.FontSize.base)
  }
}

/** The tail of `npm ci` output, one ellipsized monospace line each. */
@Composable
internal fun ProgressLines(lines: List<String>, modifier: Modifier = Modifier) {
  Column(modifier = modifier.fillMaxWidth()) {
    lines.forEach { line ->
      Text(
        text = line,
        color = voidColors.foregroundMuted,
        fontFamily = FontFamily.Monospace,
        fontSize = VoidTokens.FontSize.code,
        lineHeight = VoidTokens.LineHeight.code,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

private val ButtonPadding = PaddingValues(horizontal = VoidTokens.Spacing.s16, vertical = VoidTokens.Spacing.s6)
private val BADGE_SIZE = 28.dp
private val STEP_TEXT_LINE_HEIGHT = 19.sp
private val CARD_TITLE_LINE_HEIGHT = 20.sp
