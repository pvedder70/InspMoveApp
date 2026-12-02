package de.inspectius.move.ui.permission

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow

/**
 * Gemeinsame Leiste im flachen Stil: Zurück-Pfeil links (wenn [onBack] gesetzt),
 * Logout rechts (wenn [onLogout] gesetzt) mit Bestätigungsdialog.
 * Der Dialog hängt in dieser Funktion, damit er nicht in jedem Screen neu gebaut werden muss.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val scheme = MaterialTheme.colorScheme
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    if (showLogoutDialog && onLogout != null) {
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

    TopAppBar(
        title = {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                }
            }
        },
        actions = {
            if (onLogout != null) {
                IconButton(onClick = { showLogoutDialog = true }) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Abmelden")
                }
            }
        },
        // Flache Leiste im Hintergrundton, nur die Icons tragen den Akzent
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = scheme.primary,
            scrolledContainerColor = scheme.primary,
            titleContentColor = scheme.onPrimary,
            navigationIconContentColor = scheme.onPrimary,
            actionIconContentColor = scheme.onPrimary,
        ),
        scrollBehavior = scrollBehavior,
    )
}