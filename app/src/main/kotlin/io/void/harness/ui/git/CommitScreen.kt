package io.void.harness.ui.git

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.void.harness.R
import io.void.harness.agent.AgentProcess
import io.void.harness.appGraph
import io.void.harness.git.CommitDiffState
import io.void.harness.git.CommitTab
import io.void.harness.ui.chat.MenuButton
import io.void.harness.ui.components.HeaderBar
import io.void.harness.ui.components.IconButton28
import io.void.harness.ui.components.SheetRow
import io.void.harness.ui.components.VoidSheet
import io.void.harness.ui.files.ExplorerToggle
import io.void.harness.ui.sidebar.tildePath
import io.void.harness.ui.theme.VoidTokens
import io.void.harness.ui.theme.voidColors
import io.void.harness.ui.workspace.CloseSplitButton
import io.void.harness.ui.workspace.PaneControls
import io.void.harness.ui.workspace.TabCountButton
import io.void.harness.ui.workspace.rememberWorkspaceTabs
import io.void.harness.workspace.WorkspaceTab

/**
 * One open commit in a pane: the workspace header with the commit's title, the workspace's tab
 * button, the commit's actions and the explorer toggle, which act through [controls], then just what the commit
 * changed, every file unfolded, as the Changes tab draws a diff. It follows the global Wrap lines and Hide whitespace
 * settings; hiding whitespace reads the commit again with git's `-w`. A commit never changes, so it's read once per
 * whitespace setting.
 */
@Composable
internal fun CommitScreen(commit: CommitTab, controls: PaneControls, modifier: Modifier = Modifier) {
  val graph = LocalContext.current.appGraph
  val hello by graph.hostClient.lastHello.collectAsStateWithLifecycle()
  val tabs = rememberWorkspaceTabs(controls.pane, commit.cwd)
  val state by commit.state.collectAsStateWithLifecycle()
  val hideWhitespace by graph.preferences.diffHideWhitespace.collectAsStateWithLifecycle()
  val wrapLines by graph.preferences.diffWrapLines.collectAsStateWithLifecycle()
  var actionsOpen by remember(commit) { mutableStateOf(false) }
  // A fresh list per commit, so switching commits never carries the old one's scroll position over.
  val list = remember(commit) { LazyListState() }
  LaunchedEffect(commit, hideWhitespace) { commit.load(hideWhitespace) }

  Column(modifier = modifier.fillMaxSize().background(voidColors.surface0)) {
    HeaderBar(
      title = commit.title,
      subtitle = hello?.home?.let { tildePath(commit.cwd, it) } ?: commit.cwd,
      leading = { MenuButton(controls.onToggleSidebar) },
      trailing = {
        TabCountButton(count = tabs.count, onClick = controls.onOpenTabs)
        IconButton28(
          icon = R.drawable.ic_lucide_ellipsis,
          contentDescription = stringResource(R.string.git_commit_actions),
          onClick = { actionsOpen = true },
        )
        ExplorerToggle(controls.onToggleExplorer)
        CloseSplitButton(controls)
      },
    )
    val body = Modifier.weight(1f)
    when (val shown = state) {
      CommitDiffState.Loading -> DiffNote(text = null, modifier = body, loading = true)

      CommitDiffState.NotFound -> DiffNote(stringResource(R.string.git_commit_not_found), body)

      is CommitDiffState.Failed -> DiffNote(shown.message.ifEmpty { stringResource(R.string.git_refresh_failed) }, body)

      is CommitDiffState.Loaded -> when {
        shown.document.tooLarge -> DiffTooLarge(body)

        shown.document.sections.isEmpty() -> DiffNote(stringResource(R.string.git_empty), body)

        else -> DiffView(
          document = shown.document,
          wrapLines = wrapLines,
          collapsed = emptySet(),
          onToggle = null,
          state = list,
          modifier = body,
          contentPadding = PaddingValues(
            bottom = VoidTokens.Spacing.s16 + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
          ),
        )
      }
    }
  }

  if (actionsOpen) {
    CommitActionsSheet(onClose = {
      controls.onCloseTab(WorkspaceTab.Commit(commit))
    }, onDismiss = { actionsOpen = false })
  }
}

/** A commit tab's actions: close it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CommitActionsSheet(onClose: () -> Unit, onDismiss: () -> Unit) {
  VoidSheet(onDismissRequest = onDismiss) {
    SheetRow(
      label = stringResource(R.string.git_commit_close),
      icon = R.drawable.ic_lucide_x,
      labelColor = voidColors.destructive,
      onClick = {
        onDismiss()
        onClose()
      },
    )
  }
}
