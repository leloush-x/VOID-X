package io.voidharness.ui.settings

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import io.voidharness.AppGraph
import io.voidharness.R
import io.voidharness.host.HostRejected
import io.voidharness.ui.components.SnackbarStackState
import java.io.IOException
import kotlinx.coroutines.launch

@Composable
internal fun NoticeSettingsSection(graph: AppGraph, snackbar: SnackbarStackState) {
  val scope = rememberCoroutineScope()
  val failed = stringResource(R.string.provider_failed)
  val showFailure = { scope.launch { snackbar.show(failed) } }
  var values by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
  LaunchedEffect(graph.hostClient) {
    try {
      values = graph.hostClient.noticeSettings()
    } catch (_: IOException) {
      showFailure()
    } catch (_: HostRejected) {
      showFailure()
    }
  }
  SettingsSection(title = stringResource(R.string.settings_section_notices)) {
    NOTICE_SETTINGS.forEachIndexed { index, (key, label) ->
      if (index > 0) SettingsDivider()
      val enabled = values[key] == true
      SettingsRow(
        title = stringResource(label),
        modifier =
          Modifier.toggleable(
            value = enabled,
            role = Role.Switch,
            onValueChange = { on ->
              scope.launch {
                try {
                  graph.hostClient.setNoticeSetting(key, on)
                  values = values + (key to on)
                } catch (_: IOException) {
                  showFailure()
                } catch (_: HostRejected) {
                  showFailure()
                }
              }
            },
          ),
      ) {
        Switch(checked = enabled, onCheckedChange = null)
      }
    }
  }
  SettingsCaption(text = stringResource(R.string.settings_notices_caption))
}

/** Pi's transcript notice keys and the resources that name them, in the order shown. */
private val NOTICE_SETTINGS =
  listOf(
    "cacheMisses" to R.string.settings_notice_cache_misses,
    "cacheWarming" to R.string.settings_notice_cache_warming,
    "compactionCosts" to R.string.settings_notice_compaction_costs,
    "reasoningDrops" to R.string.settings_notice_reasoning_drops,
  )
