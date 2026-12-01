package io.voidharness.ui.theme

import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import io.voidharness.ui.theme.VoidTokens.Spacing

/** M3 Expressive spring specs, built with Compose's `spring()` so they work in any material3 version. */
object M3ESpring {
  /** Small components: switch thumbs, pressed corners, nav indicators, icon micro-motion. ~360ms expressive. */
  val fastSpatial = spring(dampingRatio = 0.6, stiffness = 800f)

  /** Cards expanding, list placement, digit roll, shape morph. ~430ms expressive. */
  val defaultSpatial = spring(dampingRatio = 0.8, stiffness = 380f)

  /** Screen transitions, hero travel. ~600ms expressive. */
  val slowSpatial = spring(dampingRatio = 0.8, stiffness = 200f)

  /** State layers, icon fill, label fading. ~150ms expressive. Never overshoots. */
  val fastEffects = spring(dampingRatio = 1.0, stiffness = 3800f)

  /** Container tone changes, content cross-fade. ~230ms expressive. Never overshoots. */
  val defaultEffects = spring(dampingRatio = 1.0, stiffness = 1600f)

  /** Scrims, whole-screen fades. ~330ms expressive. Never overshoots. */
  val slowEffects = spring(dampingRatio = 1.0, stiffness = 800f)
}

/** True when the system has turned animations off (Remove animations → animator duration scale 0). */
@Composable
fun rememberReducedMotion(): Boolean {
  val context = LocalContext.current
  return remember(context) {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
  }
}

/** Semantic haptic events; map product moments onto these, never raw constants. */
enum class ExpressiveHaptic {
  Tick,
  Tap,
  Confirm,
  Reject,
  LongPress,
  Start,
  Stop,
}

fun View.expressiveHaptic(kind: ExpressiveHaptic) {
  val constant = when (kind) {
    ExpressiveHaptic.Tick -> HapticFeedbackConstants.CLOCK_TICK
    ExpressiveHaptic.Tap -> HapticFeedbackConstants.KEYBOARD_TAP
    ExpressiveHaptic.Confirm -> HapticFeedbackConstants.CONFIRM
    ExpressiveHaptic.Reject -> HapticFeedbackConstants.REJECT
    ExpressiveHaptic.LongPress -> HapticFeedbackConstants.LONG_PRESS
    ExpressiveHaptic.Start -> HapticFeedbackConstants.GESTURE_START
    ExpressiveHaptic.Stop -> HapticFeedbackConstants.GESTURE_END
  }
  performHapticFeedback(constant)
}

/** The corner radius a pill tightens to when pressed, by button size. */
fun pressMorphRadius(size: Int): Dp = when (size) {
  1 -> Spacing.s2

  // small
  2 -> Spacing.s4

  // medium
  else -> Spacing.s6 // large
}

/** Emphasized type styles are heavier twins of Material styles (M3E behaviour, no expressive API needed). */
fun FontWeight.emphasized(): FontWeight = when (this) {
  FontWeight.Normal, FontWeight.Medium -> FontWeight.Bold
  FontWeight.Bold -> FontWeight.ExtraBold
  else -> this
}
