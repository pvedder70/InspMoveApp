package de.inspectius.move.ui.items

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import de.inspectius.move.data.local.ItemEntity
import de.inspectius.move.data.toUserMessage
import de.inspectius.move.ui.permission.AppTopBar
import kotlinx.coroutines.flow.flowOf

/**
 * Benötigt zusätzlich: androidx.paging:paging-compose
 * ANNAHMEN: ItemEntity(id: Long, title: String, description: String, sortIndex: Int),
 *           Throwable.toUserMessage() existiert (aus deinem LoginViewModel).
 */
@Composable
fun ItemListScreen(
    onItemClick: (Long, String) -> Unit,
    vm: ItemListViewModel = hiltViewModel(),
) {
    val pagingItems = vm.items.collectAsLazyPagingItems()
    ItemListContent(
        pagingItems = pagingItems,
        onItemClick = onItemClick,
        onLogout = vm::logout,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemListContent(
    pagingItems: LazyPagingItems<ItemEntity>,
    onItemClick: (Long, String) -> Unit,
    onLogout: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val snackbarHostState = remember { SnackbarHostState() }
    // Bei nur 480 px Höhe: Topbar blendet sich beim Scrollen aus
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val listState = rememberLazyListState()
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    val refreshState = pagingItems.loadState.refresh
    val appendState = pagingItems.loadState.append
    val isEmpty = pagingItems.itemCount == 0

    // Refresh schlägt fehl, obwohl gecachte Daten da sind (z. B. offline): Hinweis per Snackbar
    LaunchedEffect(refreshState) {
        if (refreshState is LoadState.Error && pagingItems.itemCount > 0) {
            snackbarHostState.showSnackbar(refreshState.error.toUserMessage())
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Abmelden?") },
            text = { Text("Du musst dich danach erneut anmelden.") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) { Text("Abmelden") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Abbrechen") }
            },
        )
    }

    // Farbiger Hintergrund: sanfter Verlauf, Scaffold selbst ist transparent
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(scheme.primaryContainer, scheme.surface)))
    ) {

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection) ,
            containerColor = Color.Transparent,
            topBar = {
                AppTopBar(
                    title = "Einträge",
                    onBack = null,
                    onLogout = onLogout,
                    scrollBehavior = scrollBehavior,
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { padding ->
            PullToRefreshBox(
                // Beim allerersten Laden (leere Liste) zeigt die Liste selbst einen Spinner
                isRefreshing = refreshState is LoadState.Loading && !isEmpty,
                onRefresh = pagingItems::refresh,
                modifier = Modifier.padding(padding).fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    // Einträge untereinander und horizontal mittig
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (isEmpty) {
                        when (refreshState) {
                            is LoadState.Loading -> item { InitialLoading() }
                            is LoadState.Error -> item {
                                FullScreenError(refreshState.error.toUserMessage(), onRetry = pagingItems::retry)
                            }
                            is LoadState.NotLoading -> item { EmptyState() }
                        }
                    }

                    items(count = pagingItems.itemCount, key = pagingItems.itemKey { it.id }) { index ->
                        pagingItems[index]?.let { item ->
                            ItemCard(
                                title = item.title,
                                onClick = { onItemClick(item.id, "car") },
                                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                            )
                        }
                    }

                    // Nachladen am Listenende
                    when (appendState) {
                        is LoadState.Loading -> item { AppendLoading() }
                        is LoadState.Error -> item {
                            AppendError(appendState.error.toUserMessage(), onRetry = pagingItems::retry)
                        }
                        is LoadState.NotLoading -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemCard(title: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier,
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        title.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InitialLoading() {
    Box(Modifier.fillMaxWidth().padding(vertical = 64.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun AppendLoading() {
    Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
    }
}

@Composable
private fun AppendError(message: String, onRetry: () -> Unit) {
    Row(
        Modifier.widthIn(max = 520.dp).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRetry) { Text("Erneut versuchen") }
    }
}

@Composable
private fun FullScreenError(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            Icons.Outlined.ErrorOutline,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.error,
        )
        Text(message, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Button(onClick = onRetry, shape = RoundedCornerShape(12.dp)) { Text("Erneut versuchen") }
    }
}

@Composable
private fun EmptyState() {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Outlined.Inbox,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Text("Keine Einträge vorhanden", style = MaterialTheme.typography.titleMedium)
        Text(
            "Zum Aktualisieren nach unten ziehen",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun previewPagingItems(list: List<ItemEntity>): LazyPagingItems<ItemEntity> =
    flowOf(PagingData.from(list)).collectAsLazyPagingItems()

@Preview(name = "854x480", widthDp = 854, heightDp = 480)
@Composable
private fun ItemListPreview() {
    MaterialTheme {
        ItemListContent(
            pagingItems = previewPagingItems(
                List(8) { ItemEntity(it.toLong(), "Beispieleintrag ${it + 1}", "Beschreibung", it) }
            ),
            onItemClick = {id, cat -> }, onLogout = {},
        )
    }
}

@Preview(name = "Leer", widthDp = 854, heightDp = 480)
@Composable
private fun ItemListEmptyPreview() {
    MaterialTheme {
        ItemListContent(
            pagingItems = previewPagingItems(emptyList()),
            onItemClick = { id, cat ->
              //  val summe = zahl1 + zahl2
              //  println("Die Summe ist: $summe")
            }, onLogout = {},
        )
    }
}