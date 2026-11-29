package io.void.harness.ui.theme

import androidx.compose.ui.text.font.FontFamily

/** Font helpers for ᴠᴏɪᴅ UI, compatible with ported subagent components. */
object VoidFonts {
  /** Ligatures and contextual alternates off, tabular figures on for ticking counters. */
  const val TABULAR = "liga 0, calt 0, tnum"
  const val FEATURES = "liga 0, calt 0"

  val mono: FontFamily = FontFamily.Monospace
  val ui: FontFamily = FontFamily.Default
}
