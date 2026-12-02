package de.inspectius.move.ui.items

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.inspectius.move.data.local.ItemEntity
import de.inspectius.move.ui.permission.AppTopBar

/**
 * ANNAHMEN (bitte an dein ViewModel anpassen):
 *  - state.item: Item? (title: String, description: String), state.isLoading, state.error
 *  - vm.refresh()
 *  - vm.logout(): NEU, siehe Hinweis in der Antwort (ItemDetailViewModel braucht AuthRepository)
 */
@Composable
fun ItemDetailScreen(
    onBack: () -> Unit,
    vm: ItemDetailViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    ItemDetailContent(
        item = state.item,
        isLoading = state.isLoading,
        error = state.error,
        onBack = onBack,
        onRefresh = vm::refresh,
        onLogout = vm::logout,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailContent(
    item: ItemEntity?,
    isLoading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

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

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(scheme.primaryContainer, scheme.surface)))
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = Color.Transparent,
            topBar = {
                AppTopBar(
                    title = "Details",
                    onBack = onBack,
                    onLogout = onLogout,
                    scrollBehavior = scrollBehavior,
                )
            },
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when {
                    item != null -> Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DetailCard(title = item.title, description = item.description)
                        // Fehler beim Aktualisieren, obwohl gecachte Daten da sind
                        if (error != null) ErrorBanner(error, onRefresh)
                    }

                    isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                    else -> NotFoundCard(error, onRefresh, Modifier.align(Alignment.Center))
                }
            }
        }
    }
}

@Composable
private fun DetailCard(title: String, description: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
    ) {
        Column(
            Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        title.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            HorizontalDivider()
            Text(
                description,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ErrorBanner(message: String, onRetry: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(start = 16.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onRetry) { Text("Erneut versuchen") }
        }
    }
}

@Composable
private fun NotFoundCard(error: String?, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.padding(16.dp).widthIn(max = 420.dp),
    ) {
        Column(
            Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                Icons.Outlined.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.error,
            )
            Text(
                error ?: "Eintrag nicht gefunden",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onRetry, shape = RoundedCornerShape(12.dp)) { Text("Erneut versuchen") }
        }
    }
}

@Preview(name = "Detail 854x480", widthDp = 854, heightDp = 480)
@Composable
private fun DetailPreview() {
    MaterialTheme {
        ItemDetailContent(
            item = ItemEntity(id = 1, title = "Beispieleintrag", description = "Hier steht eine längere Beschreibung des Eintrags. ".repeat(6),1),
            isLoading = false, error = null, onBack = {}, onRefresh = {}, onLogout = {},
        )
    }
}

@Preview(name = "Detail mit Fehler", widthDp = 854, heightDp = 480)
@Composable
private fun DetailErrorPreview() {
    MaterialTheme {
        ItemDetailContent(
            item = ItemEntity(id = 1, title = "Beispieleintrag", description = "Kurze Beschreibung.",1),
            isLoading = false, error = "Aktualisierung fehlgeschlagen", onBack = {}, onRefresh = {}, onLogout = {},
        )
    }
}

@Preview(name = "Nicht gefunden", widthDp = 854, heightDp = 480)
@Composable
private fun DetailNotFoundPreview() {
    MaterialTheme {
        ItemDetailContent(
            item = null, isLoading = false, error = null, onBack = {}, onRefresh = {}, onLogout = {},
        )
    }
}