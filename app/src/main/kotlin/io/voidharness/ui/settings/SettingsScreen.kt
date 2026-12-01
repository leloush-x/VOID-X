@file:Suppress("TooManyFunctions")

package io.voidharness.ui.settings

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.voidharness.AppGraph
import io.voidharness.R
import io.voidharness.appGraph
import io.voidharness.data.BundledExtension
import io.voidharness.data.PiExtensionUpdate
import io.voidharness.data.PiExtensionUpdateOutcome
import io.voidharness.data.Preferences
import io.voidharness.ui.chat.ConfirmDialog
import io.voidharness.ui.components.HeaderBar
import io.voidharness.ui.components.IconButton28
import io.voidharness.ui.components.LucideIcon
import io.voidharness.ui.components.PrimaryTonalCard
import io.voidharness.ui.components.SnackbarStack
import io.voidharness.ui.components.SnackbarStackState
import io.voidharness.ui.components.VoidRing
import io.voidharness.ui.theme.ThemeMode
import io.voidharness.ui.theme.ThemePreview
import io.voidharness.ui.theme.ThemeState
import io.voidharness.ui.theme.ThemeSwatchRow
import io.voidharness.ui.theme.VoidColors
import io.voidharness.ui.theme.VoidTokens
import io.voidharness.ui.theme.themeState
import io.voidharness.ui.theme.voidColors
import java.security.MessageDigest
import kotlinx.coroutines.launch

/** Paseo-style settings: providers, agent, appearance, notifications, Wolfi OS, advanced and about cards under a header. */
@Composable
internal fun SettingsScreen(
  onBack: () -> Unit,
  onOpenPermissions: () -> Unit,
  onOpenProviders: () -> Unit,
  onOpenBackups: () -> Unit,
  onOpenAdvanced: () -> Unit,
  onOpenLicenses: () -> Unit,
) {
  val graph = LocalContext.current.appGraph
  val snackbar = remember { SnackbarStackState() }
  Box(modifier = Modifier.fillMaxSize().background(voidColors.surface0)) {
    Column(modifier = Modifier.fillMaxSize()) {
      HeaderBar(
        title = stringResource(R.string.settings_title),
        leading = {
          IconButton28(
            icon = R.drawable.ic_lucide_chevron_left,
            contentDescription = stringResource(R.string.settings_back),
            onClick = onBack,
          )
        },
      )
      SettingsContent(
        graph = graph,
        snackbar = snackbar,
        onOpenProviders = onOpenProviders,
        onOpenPermissions = onOpenPermissions,
        onOpenBackups = onOpenBackups,
        onOpenAdvanced = onOpenAdvanced,
        onOpenLicenses = onOpenLicenses,
      )
    }
    SnackbarStack(
      snackbar,
      Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(VoidTokens.Spacing.s16),
    )
  }
}

/** Profile hero for the settings screen: the chosen palette and mode in a tonal card (one hero per screen). */
@Composable
private fun SettingsHero(selection: ThemeState) {
  val colors = voidColors
  val selected = selection.selectedTheme
  PrimaryTonalCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = stringResource(selected.titleRes),
        style = MaterialTheme.typography.headlineMedium,
        color = colors.accentForeground,
      )
      Text(
        text = selection.mode.name.lowercase().capitalize(),
        color = colors.accentForeground.copy(alpha = 0.9f),
        fontSize = VoidTokens.FontSize.sm,
      )
    }
  }
}

@Composable
private fun SettingsContent(
  graph: AppGraph,
  snackbar: SnackbarStackState,
  onOpenProviders: () -> Unit,
  onOpenPermissions: () -> Unit,
  onOpenBackups: () -> Unit,
  onOpenAdvanced: () -> Unit,
  onOpenLicenses: () -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = VoidTokens.Spacing.s16, vertical = VoidTokens.Spacing.s24),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = VoidTokens.contentMaxWidth).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s24),
    ) {
      SettingsHero(preferences = graph.preferences, selection = themeState)
      ProvidersSection(onOpenProviders = onOpenProviders)
      AgentSection(graph = graph, snackbar = snackbar, onOpenBackups = onOpenBackups)
      NoticeSettingsSection(graph = graph, snackbar = snackbar)
      ExtensionsSection(graph = graph, snackbar = snackbar)
      AppearanceSection(preferences = graph.preferences)
      NotificationsSection(preferences = graph.preferences)
      RuntimeSection(graph = graph, onOpenPermissions = onOpenPermissions)
      AdvancedSection(onOpenAdvanced = onOpenAdvanced)
      AboutSection(onOpenLicenses = onOpenLicenses)
    }
  }
}

/** One row into the providers page. */
@Composable
private fun ProvidersSection(onOpenProviders: () -> Unit) {
  SettingsSection(title = stringResource(R.string.settings_section_providers)) {
    SettingsRow(
      title = stringResource(R.string.providers_title),
      onClick = onOpenProviders,
      leading = {
        LucideIcon(icon = R.drawable.ic_lucide_plug, contentDescription = null, tint = voidColors.foregroundMuted)
      },
    ) {
      LucideIcon(
        icon = R.drawable.ic_lucide_chevron_right,
        contentDescription = null,
        tint = voidColors.foregroundMuted,
      )
    }
  }
}

@Composable
private fun AgentSection(graph: AppGraph, snackbar: SnackbarStackState, onOpenBackups: () -> Unit) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val hello by graph.hostClient.lastHello.collectAsStateWithLifecycle()
  val reloaded = stringResource(R.string.settings_reload_agents_done)
  val configFolder = stringResource(R.string.settings_config_folder)
  val configDir = hello?.configDir?.takeIf { it.isNotEmpty() }
  SettingsSection(title = stringResource(R.string.settings_section_agent)) {
    SettingsRow(
      title = stringResource(R.string.settings_reload_agents),
      onClick = {
        graph.registry.reloadIdle()
        scope.launch { snackbar.show(reloaded) }
      },
    )
    SettingsDivider()
    UpdateExtensionsRow(update = graph.piExtensionUpdate, snackbar = snackbar)
    SettingsDivider()
    SettingsRow(
      title = configFolder,
      subtitle = configDir ?: stringResource(R.string.settings_config_folder_unknown),
    ) {
      if (configDir != null) {
        IconButton28(
          icon = R.drawable.ic_lucide_copy,
          contentDescription = stringResource(R.string.settings_copy),
          onClick = { copyToClipboard(context, configFolder, configDir) },
          tint = voidColors.foregroundMuted,
        )
      }
    }
    SettingsDivider()
    SettingsRow(
      title = stringResource(R.string.backups_title),
      onClick = onOpenBackups,
      leading = {
        LucideIcon(
          icon = R.drawable.ic_lucide_archive_restore,
          contentDescription = null,
          tint = voidColors.foregroundMuted,
        )
      },
    ) {
      Chevron()
    }
  }
}

/**
 * Runs `pi update --extensions` once confirmed, showing Pi's latest output while it runs and how it ended in a
 * snackbar, including when it ended while settings were closed.
 */
@Composable
private fun UpdateExtensionsRow(update: PiExtensionUpdate, snackbar: SnackbarStackState) {
  val scope = rememberCoroutineScope()
  val running by update.running.collectAsStateWithLifecycle()
  val progress by update.progress.collectAsStateWithLifecycle()
  val outcome by update.outcome.collectAsStateWithLifecycle()
  var confirming by rememberSaveable { mutableStateOf(false) }
  val updated = stringResource(R.string.settings_update_extensions_done)
  val failed = stringResource(R.string.provider_failed)
  LaunchedEffect(outcome) {
    val ended = outcome ?: return@LaunchedEffect
    val message = when (ended) {
      PiExtensionUpdateOutcome.Updated -> updated
      is PiExtensionUpdateOutcome.Failed -> ended.message ?: failed
    }
    // Acknowledging changes this effect's key and cancels it, so the snackbar shows from the row's own scope.
    scope.launch { snackbar.show(message) }
    update.acknowledge()
  }
  SettingsRow(
    title = stringResource(R.string.settings_update_extensions),
    subtitle = if (running) progress ?: stringResource(R.string.settings_update_extensions_running) else null,
    enabled = !running,
    onClick = { confirming = true },
  ) {
    if (running) VoidRing()
  }
  if (confirming) {
    ConfirmDialog(
      title = stringResource(R.string.settings_update_extensions_title),
      text = stringResource(R.string.settings_update_extensions_text),
      confirmLabel = stringResource(R.string.settings_update_extensions_confirm),
      onConfirm = {
        confirming = false
        update.start()
      },
      onDismiss = { confirming = false },
    )
  }
}

/**
 * A switch for each extension ᴠᴏɪᴅ x bundles. A change reloads idle chats so they pick it up at once; a working chat
 * picks it up when its agent next starts.
 */
@Composable
private fun ExtensionsSection(graph: AppGraph, snackbar: SnackbarStackState) {
  val disabled by graph.preferences.disabledExtensions.collectAsStateWithLifecycle()
  var panelOpen by rememberSaveable { mutableStateOf(false) }
  Column(verticalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s12)) {
    SettingsSection(title = stringResource(R.string.settings_section_extensions)) {
      BundledExtension.entries.forEachIndexed { index, extension ->
        if (index > 0) SettingsDivider()
        val enabled = extension.id !in disabled
        val toggle = { on: Boolean ->
          graph.preferences.setExtensionEnabled(extension, on)
          graph.sessionRepository.forgetExtensionUi()
          graph.registry.reloadIdle()
        }
        SettingsRow(
          title = stringResource(extension.title),
          subtitle = stringResource(extension.summary),
          modifier = Modifier.toggleable(value = enabled, role = Role.Switch, onValueChange = toggle),
        ) {
          Switch(checked = enabled, onCheckedChange = null)
        }
      }
    }
    DashedActionRow(
      label = stringResource(R.string.settings_more_extensions),
      icon = R.drawable.ic_lucide_settings,
      onClick = { panelOpen = true },
    )
    InstallPackageRow(graph = graph, snackbar = snackbar)
    SettingsCaption(text = stringResource(R.string.settings_extensions_caption))
  }
  if (panelOpen) {
    MoreExtensionsPanel(graph = graph, snackbar = snackbar, onDismiss = { panelOpen = false })
  }
}

@Composable
private fun AppearanceSection(preferences: Preferences) {
  val theme by preferences.theme.collectAsStateWithLifecycle()
  val selection = themeState
  val currentAccent by preferences.accentColor.collectAsStateWithLifecycle()
  SettingsSection(title = stringResource(R.string.settings_section_appearance)) {
    ThemePreview(
      mode = theme,
      modifier = Modifier.padding(horizontal = VoidTokens.Spacing.s12, vertical = VoidTokens.Spacing.s12),
    )
    SettingsDivider()
    ThemeSwatchRow(
      mode = theme,
      selected = selection.selectedTheme,
      onSelect = { curated ->
        selection.selectedTheme = curated
        preferences.setCuratedTheme(curated.rawValue)
      },
      modifier = Modifier.padding(horizontal = VoidTokens.Spacing.s12),
    )
    SettingsDivider()
    SettingsRow(title = stringResource(R.string.settings_theme)) {
      SegmentedControl(
        options = listOf(ThemeMode.Light, ThemeMode.Dark, ThemeMode.AMOLED, ThemeMode.System),
        selected = theme,
        onSelect = preferences::setTheme,
      ) { mode, isSelected ->
        val colors = voidColors
        LucideIcon(
          icon =
            when (mode) {
              ThemeMode.Light -> R.drawable.ic_lucide_sun
              ThemeMode.Dark -> R.drawable.ic_lucide_moon
              ThemeMode.AMOLED -> R.drawable.ic_lucide_circle
              ThemeMode.System -> R.drawable.ic_lucide_monitor
            },
          contentDescription =
            stringResource(
              when (mode) {
                ThemeMode.Light -> R.string.settings_theme_light
                ThemeMode.Dark -> R.string.settings_theme_dark
                ThemeMode.AMOLED -> R.string.settings_theme_amoled
                ThemeMode.System -> R.string.settings_theme_system
              },
            ),
          tint = if (isSelected) colors.foreground else colors.foregroundMuted,
        )
      }
    }
    SettingsCaption(text = stringResource(R.string.settings_accent_color_summary))
    AccentSwatches(currentAccent = currentAccent, preferences = preferences, colors = voidColors)
  }
  if (theme == ThemeMode.AMOLED) {
    SettingsCaption(text = stringResource(R.string.settings_theme_amoled_summary))
  }
}

/** Whether chats that finish or need an answer off screen show in the pill; Android's own settings cover the rest. */
@Composable
private fun NotificationsSection(preferences: Preferences) {
  val enabled by preferences.inAppNotifications.collectAsStateWithLifecycle()
  SettingsSection(title = stringResource(R.string.settings_section_notifications)) {
    SettingsRow(
      title = stringResource(R.string.settings_in_app_notifications),
      subtitle = stringResource(R.string.settings_in_app_notifications_summary),
      modifier = Modifier.toggleable(
        value = enabled,
        role = Role.Switch,
        onValueChange = preferences::setInAppNotifications,
      ),
    ) {
      Switch(checked = enabled, onCheckedChange = null)
    }
  }
}

/** One row into the advanced page. */
@Composable
private fun AdvancedSection(onOpenAdvanced: () -> Unit) {
  SettingsSection(title = null) {
    SettingsRow(
      title = stringResource(R.string.settings_advanced),
      onClick = onOpenAdvanced,
      leading = {
        LucideIcon(icon = R.drawable.ic_lucide_wrench, contentDescription = null, tint = voidColors.foregroundMuted)
      },
    ) {
      LucideIcon(
        icon = R.drawable.ic_lucide_chevron_right,
        contentDescription = null,
        tint = voidColors.foregroundMuted,
      )
    }
  }
}

/** The app's version, the certificate it is signed with, and a row into the open-source licences it ships. */
@Composable
private fun AboutSection(onOpenLicenses: () -> Unit) {
  val context = LocalContext.current
  val version = remember(context) {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
  }
  val certificate = remember(context) { signingCertificate(context) }
  SettingsSection(title = stringResource(R.string.settings_section_about)) {
    SettingsRow(title = stringResource(R.string.settings_version)) { SettingsValue(version) }
    SettingsDivider()
    SettingsRow(
      title = stringResource(R.string.settings_signing_certificate),
      subtitle = stringResource(R.string.settings_signing_certificate_summary),
    ) { SettingsValue(certificate) }
    SettingsDivider()
    SettingsRow(title = stringResource(R.string.settings_licenses), onClick = onOpenLicenses) {
      LucideIcon(
        icon = R.drawable.ic_lucide_chevron_right,
        contentDescription = null,
        tint = voidColors.foregroundMuted,
      )
    }
  }
}

/**
 * The first half of the SHA-256 of the certificate this build is signed with, or an empty string when the platform
 * gives none. Android refuses an install with "signature verification failed" when the app on the phone was signed
 * with another key, and this is the value the release notes carry, so the two can be compared.
 */
private fun signingCertificate(context: Context): String {
  val signature = context.packageManager
    .getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
    .signingInfo
    ?.apkContentsSigners
    ?.firstOrNull()
    ?: return ""
  val digest = MessageDigest.getInstance("SHA-256").digest(signature.toByteArray()).toHexString()
  return digest.take(16)
}

/** A swatch the user taps to pick the accent colour; 0 keeps the palette's own accent. */
private data class AccentSwatch(val name: String, val color: Int)

private val AccentSwatchesList = listOf(
  AccentSwatch("Default", 0),
  AccentSwatch("Terracotta", 0xFFDD774E),
  AccentSwatch("Blue", 0xFF3B82F6),
  AccentSwatch("Green", 0xFF10B981),
  AccentSwatch("Rose", 0xFFE11D48),
)

/** A row of accent-colour dots; the chosen one keeps the settings palette's accent until changed. */
@Composable
private fun AccentSwatches(currentAccent: Int, preferences: Preferences, colors: VoidColors) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s8),
    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
  ) {
    AccentSwatchesList.forEach { swatch ->
      val selected = currentAccent == swatch.color
      val swatchColor = if (swatch.color == 0) colors.accent else androidx.compose.ui.graphics.Color(swatch.color)
      Box(
        modifier =
          Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(swatchColor)
            .border(if (selected) 2.dp else 0.dp, colors.foreground, CircleShape)
            .clickable(onClick = { preferences.setAccentColor(swatch.color) })
            .alpha(if (selected) 1f else 0.7f),
        contentAlignment = Alignment.Center,
      ) {
        if (selected) {
          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(colors.accentForeground))
        }
      }
    }
  }
}
