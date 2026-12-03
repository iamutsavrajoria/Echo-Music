package echo.music.iad1tya.ui.screens.library

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import echo.music.iad1tya.ui.component.DeletePlaylistsDialog
import echo.music.iad1tya.ui.component.FolderNameDialog
import echo.music.iad1tya.ui.component.MoveToFolderDialog
import echo.music.iad1tya.ui.component.SelectionAction
import echo.music.iad1tya.ui.component.PlaylistSelectionBar
import echo.music.iad1tya.ui.component.SelectablePlaylistGridItem
import echo.music.iad1tya.ui.component.SelectablePlaylistListItem
import echo.music.iad1tya.ui.component.FolderGridItem
import echo.music.iad1tya.ui.component.FolderListItem
import echo.music.iad1tya.db.entities.PlaylistFolderEntity
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.activity.compose.BackHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.music.innertube.utils.parseCookieString
import echo.music.iad1tya.LocalPlayerAwareWindowInsets
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.CONTENT_TYPE_HEADER
import echo.music.iad1tya.constants.CONTENT_TYPE_PLAYLIST
import echo.music.iad1tya.constants.GridItemSize
import echo.music.iad1tya.constants.GridItemsSizeKey
import echo.music.iad1tya.constants.GridThumbnailHeight
import echo.music.iad1tya.constants.InnerTubeCookieKey
import echo.music.iad1tya.constants.LibraryViewType
import echo.music.iad1tya.constants.PlaylistSortDescendingKey
import echo.music.iad1tya.constants.PlaylistSortType
import echo.music.iad1tya.constants.PlaylistSortTypeKey
import echo.music.iad1tya.constants.PlaylistViewTypeKey
import echo.music.iad1tya.constants.ShowBottomPlaylistKey
import echo.music.iad1tya.constants.ShowCachedPlaylistKey
import echo.music.iad1tya.constants.ShowDownloadedPlaylistKey
import echo.music.iad1tya.constants.ShowExportedPlaylistKey
import echo.music.iad1tya.constants.ShowLikedPlaylistKey
import echo.music.iad1tya.constants.ShowTopPlaylistKey
import echo.music.iad1tya.constants.YtmSyncKey
import echo.music.iad1tya.db.entities.Playlist
import echo.music.iad1tya.db.entities.PlaylistEntity
import echo.music.iad1tya.ui.component.AutoPlaylistButton
import echo.music.iad1tya.ui.component.LibraryPlaylistGridItem
import echo.music.iad1tya.ui.component.LibraryPlaylistListItem
import echo.music.iad1tya.ui.component.LocalMenuState
import echo.music.iad1tya.ui.component.SortHeader
import echo.music.iad1tya.utils.rememberEnumPreference
import echo.music.iad1tya.utils.rememberPreference
import echo.music.iad1tya.viewmodels.LibraryPlaylistsViewModel
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(
  ExperimentalFoundationApi::class,
  ExperimentalMaterial3Api::class,
  ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun LibraryPlaylistsScreen(
  navController: NavController,
  filterContent: @Composable () -> Unit,
  viewModel: LibraryPlaylistsViewModel = hiltViewModel(),
  initialTextFieldValue: String? = null,
  allowSyncing: Boolean = true,
) {
  val menuState = LocalMenuState.current
  val haptic = LocalHapticFeedback.current

  val coroutineScope = rememberCoroutineScope()

  var viewType by rememberEnumPreference(PlaylistViewTypeKey, LibraryViewType.GRID)
  val (sortType, onSortTypeChange) =
    rememberEnumPreference(PlaylistSortTypeKey, PlaylistSortType.CREATE_DATE)
  val (sortDescending, onSortDescendingChange) = rememberPreference(PlaylistSortDescendingKey, true)
  val gridItemSize by rememberEnumPreference(GridItemsSizeKey, GridItemSize.BIG)

  val playlists by viewModel.allPlaylists.collectAsState()
  val visiblePlaylists by viewModel.topLevelPlaylists.collectAsState()
  val folders by viewModel.folders.collectAsState()
  val folderCounts by viewModel.folderPlaylistCounts.collectAsState()

  // Multi-select + folder dialogs
  var selectionMode by remember { mutableStateOf(false) }
  val selectedIds = remember { mutableStateListOf<String>() }
  var showMoveDialog by remember { mutableStateOf(false) }
  var showNewFolderDialog by remember { mutableStateOf(false) }
  var newFolderForSelection by remember { mutableStateOf(false) }
  var showDeleteDialog by remember { mutableStateOf(false) }
  var folderToRename by remember { mutableStateOf<PlaylistFolderEntity?>(null) }
  var folderToDelete by remember { mutableStateOf<PlaylistFolderEntity?>(null) }

  fun exitSelection() {
    selectionMode = false
    selectedIds.clear()
  }

  fun toggleSelected(id: String) {
    if (id in selectedIds) selectedIds.remove(id) else selectedIds.add(id)
  }

  BackHandler(enabled = selectionMode) { exitSelection() }

  val playlistsSectionHeader =
    @Composable {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 8.dp),
      ) {
        androidx.compose.material3.Text(
          text = "Playlists",
          style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.weight(1f),
        )
        androidx.compose.material3.IconButton(
          onClick = {
            newFolderForSelection = false
            showNewFolderDialog = true
          },
        ) {
          Icon(painter = painterResource(R.drawable.folder), contentDescription = "New folder")
        }
        androidx.compose.material3.IconButton(
          onClick = { if (selectionMode) exitSelection() else selectionMode = true },
        ) {
          Icon(
            painter = painterResource(if (selectionMode) R.drawable.close else R.drawable.select_all),
            contentDescription = "Select playlists",
          )
        }
      }
    }

  val topSize by viewModel.topValue.collectAsState(initial = 50)

  val likedPlaylist =
    Playlist(
      playlist =
        PlaylistEntity(id = UUID.randomUUID().toString(), name = stringResource(R.string.liked)),
      songCount = 0,
      songThumbnails = emptyList(),
    )

  val downloadPlaylist =
    Playlist(
      playlist =
        PlaylistEntity(id = UUID.randomUUID().toString(), name = stringResource(R.string.offline)),
      songCount = 0,
      songThumbnails = emptyList(),
    )

  val topPlaylist =
    Playlist(
      playlist =
        PlaylistEntity(
          id = UUID.randomUUID().toString(),
          name = stringResource(R.string.my_top) + " $topSize",
        ),
      songCount = 0,
      songThumbnails = emptyList(),
    )

  val cachePlaylist =
    Playlist(
      playlist =
        PlaylistEntity(
          id = UUID.randomUUID().toString(),
          name = stringResource(R.string.cached_playlist),
        ),
      songCount = 0,
      songThumbnails = emptyList(),
    )

  val uploadedPlaylist =
    Playlist(
      playlist =
        PlaylistEntity(
          id = UUID.randomUUID().toString(),
          name = stringResource(R.string.uploaded_playlist),
        ),
      songCount = 0,
      songThumbnails = emptyList(),
    )

  val (showLiked) = rememberPreference(ShowLikedPlaylistKey, true)
  val (showDownloaded) = rememberPreference(ShowDownloadedPlaylistKey, true)
  val (showExported) = rememberPreference(ShowExportedPlaylistKey, true)
  val (showTop) = rememberPreference(ShowTopPlaylistKey, true)
  val (showBottom) = rememberPreference(ShowBottomPlaylistKey, true)
  val (showCached) = rememberPreference(ShowCachedPlaylistKey, true)

  val lazyListState = rememberLazyListState()
  val lazyGridState = rememberLazyGridState()

  val backStackEntry by navController.currentBackStackEntryAsState()
  val scrollToTop =
    backStackEntry?.savedStateHandle?.getStateFlow("scrollToTop", false)?.collectAsState()

  val (innerTubeCookie) = rememberPreference(InnerTubeCookieKey, "")
  val isLoggedIn = remember(innerTubeCookie) { "SAPISID" in parseCookieString(innerTubeCookie) }

  val (ytmSync) = rememberPreference(YtmSyncKey, true)

  LaunchedEffect(Unit) {
    if (ytmSync) {
      withContext(Dispatchers.IO) { viewModel.sync() }
    }
  }

  LaunchedEffect(scrollToTop?.value) {
    if (scrollToTop?.value == true) {
      when (viewType) {
        LibraryViewType.LIST -> lazyListState.animateScrollToItem(0)
        LibraryViewType.GRID -> lazyGridState.animateScrollToItem(0)
      }
      backStackEntry?.savedStateHandle?.set("scrollToTop", false)
    }
  }
  val headerContent =
    @Composable {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 16.dp),
      ) {
        SortHeader(
          sortType = sortType,
          sortDescending = sortDescending,
          onSortTypeChange = onSortTypeChange,
          onSortDescendingChange = onSortDescendingChange,
          sortTypeText = { sortType ->
            when (sortType) {
              PlaylistSortType.CREATE_DATE -> R.string.sort_by_create_date
              PlaylistSortType.NAME -> R.string.sort_by_name
              PlaylistSortType.SONG_COUNT -> R.string.sort_by_song_count
              PlaylistSortType.LAST_UPDATED -> R.string.sort_by_last_updated
            }
          },
        )

        Spacer(Modifier.weight(1f))

        Text(
          text = pluralStringResource(R.plurals.n_playlist, playlists.size, playlists.size),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.secondary,
        )

        FlowRow(
          modifier = Modifier.padding(start = 12.dp, end = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          LibraryViewType.entries.forEachIndexed { index, type ->
            ToggleButton(
              checked = viewType == type,
              onCheckedChange = { viewType = type },
              shapes =
                when (index) {
                  0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                  LibraryViewType.entries.lastIndex ->
                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                  else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
              modifier = Modifier.semantics { role = Role.RadioButton },
            ) {
              Icon(
                painter =
                  painterResource(
                    when (type) {
                      LibraryViewType.LIST -> R.drawable.list
                      LibraryViewType.GRID -> R.drawable.grid_view
                    },
                  ),
                contentDescription = null,
              )
            }
          }
        }
      }
    }

  Box(
    modifier = Modifier.fillMaxSize(),
  ) {
    when (viewType) {
      LibraryViewType.LIST -> {
        LazyColumn(
          state = lazyListState,
          contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
        ) {
          item(
            key = "filter",
            contentType = CONTENT_TYPE_HEADER,
          ) {
            filterContent()
          }

          item(
            key = "header",
            contentType = CONTENT_TYPE_HEADER,
          ) {
            headerContent()
          }

          item(
            key = "auto_playlists_grid",
            contentType = CONTENT_TYPE_HEADER,
          ) {
            FlowRow(
              maxItemsInEachRow = 2,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
              val itemModifier = Modifier.weight(1f)
              if (showLiked) {
                AutoPlaylistButton(
                  title = stringResource(R.string.liked),
                  icon = R.drawable.favorite,
                  iconTint = Color(0xFFE57373),
                  onClick = { navController.navigate("auto_playlist/liked") },
                  modifier = itemModifier,
                )
              }
              if (showDownloaded) {
                AutoPlaylistButton(
                  title = stringResource(R.string.offline),
                  icon = R.drawable.offline,
                  iconTint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                  onClick = { navController.navigate("auto_playlist/downloaded") },
                  modifier = itemModifier,
                )
              }
              if (showExported) {
                AutoPlaylistButton(
                  title = stringResource(R.string.action_exported),
                  icon = R.drawable.download,
                  iconTint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                  onClick = { navController.navigate("auto_playlist/exported") },
                  modifier = itemModifier,
                )
              }
              if (showCached) {
                AutoPlaylistButton(
                  title = stringResource(R.string.cached_playlist),
                  icon = R.drawable.cached,
                  iconTint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                  onClick = { navController.navigate("cache_playlist/cached") },
                  modifier = itemModifier,
                )
              }

              if (showTop) {
                AutoPlaylistButton(
                  title = stringResource(R.string.my_top) + " $topSize",
                  icon = R.drawable.trending_up,
                  iconTint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                  onClick = { navController.navigate("top_playlist/$topSize") },
                  modifier = itemModifier,
                )
              }

              if (showBottom) {
                AutoPlaylistButton(
                  title = stringResource(R.string.my_bottom) + " 50",
                  icon = R.drawable.trending_down,
                  iconTint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                  onClick = { navController.navigate("bottom_playlist/50") },
                  modifier = itemModifier,
                )
              }

              AutoPlaylistButton(
                title = "Taste Mix",
                icon = R.drawable.playlist_play,
                iconTint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                onClick = { navController.navigate("generate") },
                modifier = itemModifier,
              )
            }
          }

          item(
            key = "playlists_header",
            contentType = CONTENT_TYPE_HEADER,
          ) {
            playlistsSectionHeader()
          }

          if (!selectionMode) {
            items(items = folders, key = { "folder_" + it.id }) { folder ->
              FolderListItem(
                folder = folder,
                playlistCount = folderCounts[folder.id] ?: 0,
                onClick = { navController.navigate("playlist_folder/${folder.id}") },
                onRename = { folderToRename = folder },
                onDelete = { folderToDelete = folder },
                modifier = Modifier.animateItem(),
              )
            }
          }

          visiblePlaylists.let { playlists ->
            if (playlists.isEmpty()) {
              item(key = "empty_placeholder") {}
            }

            items(
              items = playlists.distinctBy { it.id },
              key = { it.id },
              contentType = { CONTENT_TYPE_PLAYLIST },
            ) { playlist ->
              if (selectionMode) {
                SelectablePlaylistListItem(
                  playlist = playlist,
                  selected = playlist.id in selectedIds,
                  onClick = { toggleSelected(playlist.id) },
                  modifier = Modifier.animateItem(),
                )
              } else {
                LibraryPlaylistListItem(
                  navController = navController,
                  menuState = menuState,
                  coroutineScope = coroutineScope,
                  playlist = playlist,
                  modifier = Modifier.animateItem(),
                )
              }
            }
          }
        }
      }
      LibraryViewType.GRID -> {
        LazyVerticalGrid(
          state = lazyGridState,
          columns =
            GridCells.Adaptive(
              minSize =
                GridThumbnailHeight + if (gridItemSize == GridItemSize.BIG) 24.dp else (-24).dp,
            ),
          contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
        ) {
          item(
            key = "filter",
            span = { GridItemSpan(maxLineSpan) },
            contentType = CONTENT_TYPE_HEADER,
          ) {
            filterContent()
          }

          item(
            key = "header",
            span = { GridItemSpan(maxLineSpan) },
            contentType = CONTENT_TYPE_HEADER,
          ) {
            headerContent()
          }

          item(
            key = "auto_playlists_grid",
            span = { GridItemSpan(maxLineSpan) },
            contentType = CONTENT_TYPE_HEADER,
          ) {
            FlowRow(
              maxItemsInEachRow = 2,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
              val itemModifier = Modifier.weight(1f)
              if (showLiked) {
                AutoPlaylistButton(
                  title = stringResource(R.string.liked),
                  icon = R.drawable.favorite,
                  iconTint = Color(0xFFE57373),
                  onClick = { navController.navigate("auto_playlist/liked") },
                  modifier = itemModifier,
                )
              }
              if (showDownloaded) {
                AutoPlaylistButton(
                  title = stringResource(R.string.offline),
                  icon = R.drawable.offline,
                  iconTint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                  onClick = { navController.navigate("auto_playlist/downloaded") },
                  modifier = itemModifier,
                )
              }
              if (showExported) {
                AutoPlaylistButton(
                  title = stringResource(R.string.action_exported),
                  icon = R.drawable.download,
                  iconTint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                  onClick = { navController.navigate("auto_playlist/exported") },
                  modifier = itemModifier,
                )
              }
              if (showCached) {
                AutoPlaylistButton(
                  title = stringResource(R.string.cached_playlist),
                  icon = R.drawable.cached,
                  iconTint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                  onClick = { navController.navigate("cache_playlist/cached") },
                  modifier = itemModifier,
                )
              }

              if (showTop) {
                AutoPlaylistButton(
                  title = stringResource(R.string.my_top) + " $topSize",
                  icon = R.drawable.trending_up,
                  iconTint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                  onClick = { navController.navigate("top_playlist/$topSize") },
                  modifier = itemModifier,
                )
              }

              if (showBottom) {
                AutoPlaylistButton(
                  title = stringResource(R.string.my_bottom) + " 50",
                  icon = R.drawable.trending_down,
                  iconTint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                  onClick = { navController.navigate("bottom_playlist/50") },
                  modifier = itemModifier,
                )
              }

              AutoPlaylistButton(
                title = "Taste Mix",
                icon = R.drawable.playlist_play,
                iconTint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                onClick = { navController.navigate("generate") },
                modifier = itemModifier,
              )
            }
          }

          item(
            key = "playlists_header",
            span = { GridItemSpan(maxLineSpan) },
            contentType = CONTENT_TYPE_HEADER,
          ) {
            playlistsSectionHeader()
          }

          if (!selectionMode) {
            items(items = folders, key = { "folder_" + it.id }) { folder ->
              FolderGridItem(
                folder = folder,
                playlistCount = folderCounts[folder.id] ?: 0,
                onClick = { navController.navigate("playlist_folder/${folder.id}") },
                onRename = { folderToRename = folder },
                onDelete = { folderToDelete = folder },
                modifier = Modifier.animateItem(),
              )
            }
          }

          visiblePlaylists.let { playlists ->
            if (playlists.isEmpty()) {
              item(span = { GridItemSpan(maxLineSpan) }) {}
            }

            items(
              items = playlists.distinctBy { it.id },
              key = { it.id },
              contentType = { CONTENT_TYPE_PLAYLIST },
            ) { playlist ->
              if (selectionMode) {
                SelectablePlaylistGridItem(
                  playlist = playlist,
                  selected = playlist.id in selectedIds,
                  onClick = { toggleSelected(playlist.id) },
                  modifier = Modifier.animateItem(),
                )
              } else {
                LibraryPlaylistGridItem(
                  navController = navController,
                  menuState = menuState,
                  coroutineScope = coroutineScope,
                  playlist = playlist,
                  modifier = Modifier.animateItem(),
                )
              }
            }
          }
        }
      }
    }

    if (selectionMode) {
      PlaylistSelectionBar(
        selectedCount = selectedIds.size,
        onSelectAll = {
          val all = visiblePlaylists.map { it.id }
          if (selectedIds.containsAll(all)) selectedIds.clear()
          else {
            selectedIds.clear()
            selectedIds.addAll(all)
          }
        },
        onClose = { exitSelection() },
        actions =
          listOf(
            SelectionAction(R.drawable.folder, "Move to folder") { showMoveDialog = true },
            SelectionAction(R.drawable.delete, "Delete") { showDeleteDialog = true },
          ),
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .windowInsetsPadding(LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom)),
      )
    }
  }

  if (showMoveDialog) {
    MoveToFolderDialog(
      folders = folders,
      onDismiss = { showMoveDialog = false },
      onPick = { folder ->
        viewModel.moveToFolder(selectedIds.toList(), folder.id)
        showMoveDialog = false
        exitSelection()
      },
      onNewFolder = {
        showMoveDialog = false
        newFolderForSelection = true
        showNewFolderDialog = true
      },
    )
  }

  if (showNewFolderDialog) {
    FolderNameDialog(
      title = "New folder",
      onDismiss = { showNewFolderDialog = false },
      onDone = { name ->
        if (newFolderForSelection) {
          viewModel.createFolder(name, selectedIds.toList())
          exitSelection()
        } else {
          viewModel.createFolder(name)
        }
        showNewFolderDialog = false
      },
    )
  }

  if (showDeleteDialog) {
    val toDelete = playlists.filter { it.id in selectedIds }
    DeletePlaylistsDialog(
      playlists = toDelete,
      onDismiss = { showDeleteDialog = false },
      onConfirm = {
        viewModel.deletePlaylists(toDelete)
        showDeleteDialog = false
        exitSelection()
      },
    )
  }

  folderToRename?.let { folder ->
    FolderNameDialog(
      title = "Rename folder",
      initialName = folder.name,
      onDismiss = { folderToRename = null },
      onDone = { name ->
        viewModel.renameFolder(folder.id, name)
        folderToRename = null
      },
    )
  }

  folderToDelete?.let { folder ->
    androidx.compose.material3.AlertDialog(
      onDismissRequest = { folderToDelete = null },
      title = { androidx.compose.material3.Text("Delete \"${folder.name}\"?") },
      text = {
        androidx.compose.material3.Text(
          "Only the folder is removed. The playlists inside it go back to your library.",
        )
      },
      confirmButton = {
        androidx.compose.material3.TextButton(
          onClick = {
            viewModel.deleteFolder(folder.id)
            folderToDelete = null
          },
        ) {
          androidx.compose.material3.Text(stringResource(R.string.delete))
        }
      },
      dismissButton = {
        androidx.compose.material3.TextButton(onClick = { folderToDelete = null }) {
          androidx.compose.material3.Text(stringResource(android.R.string.cancel))
        }
      },
    )
  }
}
