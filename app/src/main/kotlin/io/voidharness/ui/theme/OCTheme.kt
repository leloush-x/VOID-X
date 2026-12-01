package io.voidharness.ui.theme

import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.voidharness.R
import io.voidharness.appGraph

/** The palette family picked in Settings; [Void] keeps the app's original three palettes. */
enum class CuratedTheme(val rawValue: String) {
  Void("void"),
  TokyoNight("tokyonight"),
  Catppuccin("catppuccin"),
  Dracula("dracula"),
  RosePine("rosepine"),
  GitHub("github"),
  ;

  val titleRes: Int
    @StringRes get() = when (this) {
      Void -> R.string.oc_theme_fang
      TokyoNight -> R.string.oc_theme_tokyo_night
      Catppuccin -> R.string.oc_theme_catppuccin
      Dracula -> R.string.oc_theme_dracula
      RosePine -> R.string.oc_theme_rose_pine
      GitHub -> R.string.oc_theme_github
    }

  companion object {
    /** Stored by raw value; unknown or missing values fall back to [Void]. */
    fun fromRawValue(value: String?): CuratedTheme = entries.firstOrNull { it.rawValue == value } ?: Void
  }
}

/**
 * The selection the root [VoidTheme] holds and Settings drives. Writing either field re-themes the
 * app in place, because [VoidTheme] reads them during composition.
 */
class ThemeState(mode: ThemeMode = ThemeMode.System, selectedTheme: CuratedTheme = CuratedTheme.Void) {
  var mode by mutableStateOf(mode)

  var selectedTheme by mutableStateOf(selectedTheme)
}

/**
 * Seeds a [ThemeState] with [mode] and [selectedTheme] on first composition, then keeps that one instance across
 * recompositions. Callers mutate the returned state to change either value; passing a new [mode] or [selectedTheme]
 * later does not replace it. Seed [selectedTheme] from the persisted `Preferences.curatedTheme` via
 * [CuratedTheme.fromRawValue] so a chosen palette survives a restart, and persist each change in the setter.
 */
@Composable
fun rememberThemeState(
  mode: ThemeMode = ThemeMode.System,
  selectedTheme: CuratedTheme = CuratedTheme.Void,
): ThemeState = remember { ThemeState(mode, selectedTheme) }

/** Reads the selection from the nearest [VoidTheme]. The singleton is only a fallback outside one. */
private val DefaultThemeState = ThemeState()

val LocalThemeState = staticCompositionLocalOf { DefaultThemeState }

/** Shorthand for the active theme state inside composables. */
val themeState: ThemeState
  @Composable
  @ReadOnlyComposable
  get() = LocalThemeState.current

/** Resolves the palette for a mode and family. AMOLED only special-cases [CuratedTheme.Void]. */
@Composable
@ReadOnlyComposable
fun resolvedVoidColors(mode: ThemeMode, selectedTheme: CuratedTheme): VoidColors {
  val dark = when (mode) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark, ThemeMode.AMOLED -> true
  }
  return when (selectedTheme) {
    CuratedTheme.Void -> when (mode) {
      ThemeMode.System -> if (dark) DarkVoidColors else LightVoidColors
      ThemeMode.Light -> LightVoidColors
      ThemeMode.Dark -> DarkVoidColors
      ThemeMode.AMOLED -> AmoledVoidColors
    }

    CuratedTheme.TokyoNight -> if (dark) TokyoNightDarkVoidColors else TokyoNightLightVoidColors

    CuratedTheme.Catppuccin -> if (dark) CatppuccinDarkVoidColors else CatppuccinLightVoidColors

    CuratedTheme.Dracula -> if (dark) DraculaDarkVoidColors else DraculaLightVoidColors

    CuratedTheme.RosePine -> if (dark) RosePineDarkVoidColors else RosePineLightVoidColors

    CuratedTheme.GitHub -> if (dark) GitHubDarkVoidColors else GitHubLightVoidColors
  }.withCustomAccent()
}

/** Applies a user-picked custom accent colour, keeping the palette's other roles and a readable on-accent colour. */
private fun VoidColors.withCustomAccent(): VoidColors {
  val context = LocalContext.current
  val accent by context.appGraph.preferences.accentColor.collectAsStateWithLifecycle()
  return if (accent == 0) this else copy(accent = accent, accentForeground = accent.accentForeground())
}

/** The white-or-black text colour that sits on [accent], chosen by relative luminance. */
private fun Color.accentForeground(): Color {
  val lum = 0.299f * red(this) + 0.587f * green(this) + 0.114f * blue(this)
  return if (lum / 255f > 0.5f) Color(0xFF000000) else Color(0xFFFFFFFF)
}
