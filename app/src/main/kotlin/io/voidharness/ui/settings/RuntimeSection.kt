package io.voidharness.ui.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.voidharness.AppGraph
import io.voidharness.R
import io.voidharness.host.HostRejected
import io.voidharness.ui.components.SimmeringPot
import io.voidharness.ui.theme.VoidTokens
import io.voidharness.ui.theme.voidColors
import java.io.IOException
import kotlinx.coroutines.launch

/** Outcome of the last "Reinstall the ᴠᴏɪᴅ x agent" run on this screen. */
private sealed interface ReinstallOutcome {
  data class Installed(val version: String) : ReinstallOutcome

  data class Failed(val message: String) : ReinstallOutcome
}

/** Wolfi and Pi versions, the permissions page, and reinstalling the Pi runtime the manifest asks for. */
@Composable
internal fun RuntimeSection(graph: AppGraph, onOpenPermissions: () -> Unit) {
  val context = LocalContext.current
  val hostClient = graph.hostClient
  val hello by hostClient.lastHello.collectAsStateWithLifecycle()
  val installing by hostClient.installing.collectAsStateWithLifecycle()
  val runtime = remember(context, installing, hello) { graph.wolfi.status() }
  var progressLine by remember { mutableStateOf<String?>(null) }
  var outcome by remember { mutableStateOf<ReinstallOutcome?>(null) }
  val failed = stringResource(R.string.provider_failed)
  val runtimeValue = runtime.version ?: stringResource(R.string.settings_runtime_not_installed)
  val installedVersion = hello?.piVersion
  val piValue =
    installedVersion?.let { stringResource(R.string.settings_pi_version, it) }
      ?: stringResource(R.string.settings_pi_missing)
  // "latest" is a version spec, not a version: name the one installed, or say what install will fetch.
  val installLabel = installedVersion ?: stringResource(R.string.settings_pi_latest)
  val reinstall = {
    progressLine = null
    outcome = null
    // App scope: leaving Settings must not abort a half-finished npm install.
    graph.scope.launch {
      outcome = try {
        val version = graph.keepAlive.acquire("Pi install").use { hostClient.ensure { line -> progressLine = line } }
        ReinstallOutcome.Installed(version)
      } catch (failure: IOException) {
        ReinstallOutcome.Failed(failure.message ?: failed)
      } catch (rejected: HostRejected) {
        ReinstallOutcome.Failed(rejected.error)
      }
    }
  }
  SettingsSection(title = stringResource(R.string.settings_section_runtime)) {
    SettingsRow(title = stringResource(R.string.settings_runtime)) { SettingsValue(runtimeValue) }
    SettingsDivider()
    SettingsRow(title = stringResource(R.string.settings_pi_agent)) { SettingsValue(piValue) }
    SettingsDivider()
    SettingsRow(title = stringResource(R.string.settings_permissions), onClick = onOpenPermissions)
    SettingsDivider()
    ReinstallRow(
      installing = installing,
      installLabel = installLabel,
      progressLine = progressLine,
      outcome = outcome,
      onReinstall = { reinstall() },
    )
  }
}

@Composable
private fun ReinstallRow(
  installing: Boolean,
  installLabel: String,
  progressLine: String?,
  outcome: ReinstallOutcome?,
  onReinstall: () -> Unit,
) {
  val colors = voidColors
  val subtitle =
    when {
      installing -> stringResource(R.string.settings_reinstall_running, installLabel)
      outcome is ReinstallOutcome.Installed -> stringResource(R.string.settings_reinstall_done, outcome.version)
      else -> null
    }
  SettingsRow(
    title = stringResource(R.string.settings_reinstall_pi),
    subtitle = subtitle,
    enabled = !installing,
    onClick = onReinstall,
  ) {
    if (installing) SimmeringPot()
  }
  if (installing && progressLine != null) {
    Text(
      text = progressLine,
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(start = VoidTokens.Spacing.s16, end = VoidTokens.Spacing.s16, bottom = VoidTokens.Spacing.s12),
      color = colors.foregroundMuted,
      fontFamily = FontFamily.Monospace,
      fontSize = VoidTokens.FontSize.code,
      lineHeight = VoidTokens.LineHeight.code,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
  if (outcome is ReinstallOutcome.Failed && !installing) {
    SettingsCaption(
      text = outcome.message,
      modifier = Modifier.padding(start = VoidTokens.Spacing.s12, bottom = VoidTokens.Spacing.s12),
      color = colors.destructive,
    )
  }
}
