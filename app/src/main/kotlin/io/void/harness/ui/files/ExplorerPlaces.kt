package io.void.harness.ui.files

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.void.harness.R
import io.void.harness.appGraph
import io.void.harness.data.folderKey
import io.void.harness.ui.components.IconButton28
import io.void.harness.ui.sidebar.tildePath
import io.void.harness.ui.theme.VoidTokens
import io.void.harness.ui.theme.voidColors
import io.void.harness.wolfi.WolfiRuntime

/** A folder the explorer can be rooted at, shown under the name [label]. */
internal class ExplorerPlace(val path: String, @StringRes val label: Int)

/**
 * The places the explorer offers: the runtime's own root, which the app's home is, and Android's shared storage
 * beside it. Writing shared storage needs All files access, which Settings › Permissions asks for.
 */
internal fun explorerPlaces(): List<ExplorerPlace> = listOf(
  ExplorerPlace(WolfiRuntime.WOLFI_ROOT, R.string.files_place_root),
  ExplorerPlace(WolfiRuntime.SHARED_STORAGE, R.string.files_place_shared),
)

/**
 * The folders one explorer pane has shown, and which of them it shows now: the workspace it opened on, then each
 * place the user switched to. Back and forward walk the list, as a browser does.
 *
 * Held for the composition's life rather than saved, so a recreated activity starts the pane on its workspace again;
 * the trees it listed are saved (see [ExplorerTrees]), so returning to one is still free.
 */
internal class ExplorerRoots(initial: String) {
  private var roots by mutableStateOf(listOf(initial))
  private var index by mutableStateOf(0)

  /** The folder the pane shows. */
  val shown: String get() = roots.getOrElse(index) { roots.last() }

  val canGoBack: Boolean get() = index > 0

  val canGoForward: Boolean get() = index < roots.lastIndex

  fun goBack() {
    if (canGoBack) index--
  }

  fun goForward() {
    if (canGoForward) index++
  }

  /** Shows [path], dropping what forward would have shown, as a browser does. */
  fun open(path: String) {
    if (path == shown) return
    roots = roots.subList(0, index + 1) + path
    index = roots.lastIndex
  }
}

/**
 * The app's home: the folder a chat opens in, which the host reports, and the runtime's own root when no host has
 * answered yet.
 */
@Composable
internal fun rememberHome(): String {
  val hello by LocalContext.current.appGraph.hostClient.lastHello.collectAsStateWithLifecycle()
  return hello?.home?.takeIf { it.isNotEmpty() } ?: WolfiRuntime.WOLFI_ROOT
}

/**
 * The bar over the explorer's tabs: Back and Forward over the folders the panel has shown, one button per place, and
 * the folder shown last, so a panel rooted elsewhere still says where it is.
 */
@Composable
internal fun ExplorerPlaceBar(roots: ExplorerRoots) {
  val colors = voidColors
  val places = remember { explorerPlaces() }
  val home = rememberHome()
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(start = VoidTokens.Spacing.s4, end = VoidTokens.Spacing.s12, bottom = VoidTokens.Spacing.s4),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(VoidTokens.Spacing.s4),
  ) {
    IconButton28(
      icon = R.drawable.ic_lucide_chevron_left,
      contentDescription = stringResource(R.string.files_navigate_back),
      onClick = roots::goBack,
      enabled = roots.canGoBack,
      tint = colors.foregroundMuted,
      iconSize = VoidTokens.IconSize.sm,
    )
    IconButton28(
      icon = R.drawable.ic_lucide_chevron_right,
      contentDescription = stringResource(R.string.files_navigate_forward),
      onClick = roots::goForward,
      enabled = roots.canGoForward,
      tint = colors.foregroundMuted,
      iconSize = VoidTokens.IconSize.sm,
    )
    val rooted = roots.shown
    for (place in places) {
      ExplorerPlaceButton(
        place = place,
        active = folderKey(place.path) == folderKey(rooted),
        onClick = { roots.open(place.path) },
      )
    }
    Spacer(modifier = Modifier.weight(1f))
    Text(
      text = tildePath(rooted, home),
      color = colors.foregroundMuted,
      fontSize = VoidTokens.FontSize.meta,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

/** One place the explorer can be rooted at, highlighted while it is the one shown. */
@Composable
internal fun ExplorerPlaceButton(place: ExplorerPlace, active: Boolean, onClick: () -> Unit) {
  val colors = voidColors
  Text(
    text = stringResource(place.label),
    modifier = Modifier
      .clip(RoundedCornerShape(VoidTokens.Radius.md))
      .background(if (active) sidebarHighlight() else Color.Transparent)
      .clickable(onClick = onClick)
      .semantics { selected = active }
      .padding(horizontal = VoidTokens.Spacing.s8, vertical = VoidTokens.Spacing.s4),
    color = if (active) colors.foreground else colors.foregroundMuted,
    fontSize = VoidTokens.FontSize.meta,
    maxLines = 1,
  )
}
