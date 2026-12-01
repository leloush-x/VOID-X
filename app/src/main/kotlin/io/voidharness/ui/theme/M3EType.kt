package io.voidharness.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFeatureSettings
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.voidharness.ui.theme.VoidFonts
import io.voidharness.ui.theme.VoidTokens.FontSize

/** M3 Expressive type tokens mapped onto Void's font family, never raw values. */
object M3EType {
  /** One hero per screen: big numerals, tabular, weight 700. */
  val numeralLarge = TextStyle(
    fontSize = 56.sp,
    fontWeight = FontWeight(700),
    fontFeatureSettings = FontFeatureSettings("tnum"),
    lineHeight = 60.sp,
  )

  /** Secondary hero figure. */
  val numeralMedium = TextStyle(
    fontSize = 36.sp,
    fontWeight = FontWeight(700),
    fontFeatureSettings = FontFeatureSettings("tnum"),
    lineHeight = 44.sp,
  )

  /** Small hero figure. */
  val numeralSmall = TextStyle(
    fontSize = 24.sp,
    fontWeight = FontWeight(700),
    fontFeatureSettings = FontFeatureSettings("tnum"),
    lineHeight = 32.sp,
  )

  /** Uppercase mono eyebrow above titles and list groups. */
  val eyebrow = TextStyle(
    fontSize = FontSize.meta,
    fontWeight = FontWeight.Bold,
    fontFeatureSettings = FontFeatureSettings("tnum"),
    letterSpacing = 0.1.em,
  )

  /** Data readouts: codes, timestamps, hex. */
  val data = TextStyle(
    fontSize = FontSize.meta,
    fontFamily = VoidFonts.mono,
    fontFeatureSettings = FontFeatureSettings("tnum"),
  )
}
