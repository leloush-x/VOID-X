package io.void.harness.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import io.void.harness.agent.AgentProcess
import io.void.harness.appGraph
import io.void.harness.ui.chat.ChatScreen
import io.void.harness.ui.chat.ChatViews
import io.void.harness.ui.components.SnackbarStackState
import io.void.harness.ui.files.ExplorerPanel
import io.void.harness.ui.files.ExplorerSelection
import io.void.harness.ui.workspace.PaneControls
import io.void.harness.ui.workspace.WorkspaceTabScreen
import io.void.harness.workspace.Pane
import io.void.harness.workspace.PaneItem
import io.void.harness.workspace.WorkspaceTab

/** One pane's screen for what it shows: a chat, a terminal, a file or a commit, or a placeholder for nothing yet. */
@Composable
internal fun WorkspacePane(
  item: PaneItem<AgentProcess>?,
  actions: ShellActions,
  views: ChatViews,
  controls: PaneControls,
  onOpenSettings: () -> Unit,
  onOpenProviders: () -> Unit,
  onOpenOnboarding: () -> Unit,
) {
  when (item) {
    is PaneItem.Tab -> WorkspaceTabScreen(item.tab, controls)

    is PaneItem.Chat, null ->
      ChatScreen(item?.process, actions, views, controls, onOpenSettings, onOpenProviders, onOpenOnboarding)
  }
}

/**
 * Tells the dialog notifications and the chat inbox which [chats] the user sees: those shown in a pane with no side
 * panel over them, while ᴠᴏɪᴅ x is on screen and no other screen covers the panes.
 */
@Composable
internal fun ChatsOnScreen(chats: Set<AgentProcess>) {
  val chatsOnScreen = LocalContext.current.appGraph.chatsOnScreen
  LifecycleStartEffect(chats) {
    chatsOnScreen.value = chats
    onStopOrDispose { chatsOnScreen.value = emptySet() }
  }
}

/**
 * [pane]'s explorer, for the folder of [item], what the pane shows. Opening a file or a commit shows it in the pane
 * and slides back to it, as Paseo's compact explorer does; the shown file's row is highlighted. One the other pane
 * shows stays there, and [onSwapPanes] brings that pane to this side.
 */
@Composable
internal fun PaneExplorer(
  pane: Pane,
  item: PaneItem<AgentProcess>?,
  open: Boolean,
  snackbar: SnackbarStackState,
  onSwapPanes: () -> Unit,
  onClose: () -> Unit,
) {
  val graph = LocalContext.current.appGraph
  val cwd = item?.cwd
  val shownFile = ((item as? PaneItem.Tab)?.tab as? WorkspaceTab.File)?.file
  val closeOrSwap = { opened: Boolean ->
    if (!opened) onSwapPanes()
    onClose()
  }
  ExplorerPanel(
    cwd = cwd,
    open = open,
    selectedFile = shownFile?.let { ExplorerSelection(it.cwd, it.path) },
    snackbar = snackbar,
    onClose = onClose,
    onOpenFile = { root, path -> closeOrSwap(graph.files.open(pane, root, path)) },
    onOpenCommit = { root, commit -> closeOrSwap(graph.commits.open(pane, root, commit)) },
  )
}
