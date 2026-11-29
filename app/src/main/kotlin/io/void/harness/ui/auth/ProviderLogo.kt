package io.void.harness.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.void.harness.R
import io.void.harness.ui.components.LucideIcon
import io.void.harness.ui.theme.VoidTokens
import io.void.harness.ui.theme.voidColors

/** Claude's brand orange; the other marks are monochrome, so they follow the theme's foreground. */
private val ClaudeOrange = Color(0xFFD97757)

/** The brand mark beside a provider Pi ships; nothing for other providers. */
@Composable
internal fun ProviderLogo(providerId: String, modifier: Modifier = Modifier) {
  val icon = when (providerId) {
    "anthropic" -> R.drawable.ic_brand_claude
    "openai-codex" -> R.drawable.ic_brand_openai
    "google" -> R.drawable.ic_brand_gemini
    "zai" -> R.drawable.ic_brand_zai
    "kimi-coding" -> R.drawable.ic_brand_kimi
    "openrouter" -> R.drawable.ic_brand_openrouter
    "nvidia" -> R.drawable.ic_brand_nvidia
    else -> return
  }
  LucideIcon(
    icon = icon,
    contentDescription = null,
    modifier = modifier,
    size = VoidTokens.IconSize.lg,
    tint = if (providerId == "anthropic") ClaudeOrange else voidColors.foreground,
  )
}
