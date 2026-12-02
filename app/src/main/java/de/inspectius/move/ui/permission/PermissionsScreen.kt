package de.inspectius.move.ui.permission

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import de.inspectius.move.ui.theme.AppCard
import de.inspectius.move.ui.theme.AppTheme
import de.inspectius.move.ui.theme.ScreenLabel

/**
 * Manifest braucht:
 *   CAMERA, RECORD_AUDIO, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION, POST_NOTIFICATIONS
 * (Beschleunigung, Gyroskop und Kompass brauchen KEINE Laufzeitberechtigung.)
 */
enum class AppPermission(
    val title: String,
    val description: String,
    val icon: ImageVector,
    /** Alles, was beim Tippen angefragt wird. */
    val request: List<String>,
    /** Was erteilt sein muss, damit der Eintrag als "erteilt" gilt. */
    val required: List<String> = request,
    val recommended: Boolean = false,
) {
    CAMERA(
        "Kamera", "KI-Analyse, Foto-Aufnahmen, QR-Code",
        Icons.Outlined.PhotoCamera, listOf(Manifest.permission.CAMERA),
        recommended = true,
    ),
    MICROPHONE(
        "Mikrofon", "Sprachbefehle, Live-Audio, Voice-Befunde",
        Icons.Outlined.Mic, listOf(Manifest.permission.RECORD_AUDIO),
    ),
    LOCATION(
        "Standort (GPS)", "Auto-POI, Befund-Koordinaten, Karte",
        Icons.Outlined.LocationOn,
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
        // Befund-Koordinaten brauchen den genauen Standort; "ungefähr" reicht nicht.
        required = listOf(Manifest.permission.ACCESS_FINE_LOCATION),
    ),
    MOTION(
        "Bewegung & Lage", "Beschleunigung, Gyroskop, Kompass",
        Icons.Outlined.Sensors, emptyList(), // kein Laufzeit-Recht nötig -> gilt immer als erteilt
    ),
    NOTIFICATIONS(
        // Beschreibung ist von mir erfunden, im Beispielbild ist sie abgeschnitten.
        "Benachrichtigungen", "Upload-Status, Hinweise",
        Icons.Outlined.Notifications,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyList() // vor Android 13 gibt es keine Anfrage
        },
    );

    fun isGranted(context: Context): Boolean = required.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
}

enum class PermissionStatus { Open, Granted, NeedsSettings }

/** Stateful: fragt die Rechte an und liest den Zustand. [onContinue] ist immer möglich. */
@Composable
fun PermissionsScreen(onContinue: () -> Unit) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(grantedPermissions(context)) }
    // Dauerhaft abgelehnt: Android zeigt keinen Dialog mehr, dann führt Tippen in die Einstellungen.
    var blocked by remember { mutableStateOf(emptySet<AppPermission>()) }
    var pending by remember { mutableStateOf<AppPermission?>(null) }

    // Zurück aus den Systemeinstellungen: Zustand neu lesen.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = grantedPermissions(context) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val asked = pending
        pending = null
        granted = grantedPermissions(context)
        if (asked != null && asked !in granted) {
            val activity = context.findActivity()
            // Nach einer Ablehnung ist rationale == false genau dann, wenn "nicht mehr fragen" gilt.
            if (activity != null && asked.request.none {
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
                }
            ) {
                blocked = blocked + asked
            }
        }
    }

    val statuses = AppPermission.entries.associateWith { p ->
        when {
            p in granted -> PermissionStatus.Granted
            p in blocked -> PermissionStatus.NeedsSettings
            else -> PermissionStatus.Open
        }
    }

    PermissionsContent(
        statuses = statuses,
        onPermissionClick = { p ->
            when (statuses[p]) {
                PermissionStatus.Granted -> Unit
                PermissionStatus.NeedsSettings -> openAppSettings(context)
                else -> {
                    pending = p
                    launcher.launch(p.request.toTypedArray())
                }
            }
        },
        onContinue = onContinue,
    )
}

/** Zustandslos und damit previewbar. */
@Composable
fun PermissionsContent(
    statuses: Map<AppPermission, PermissionStatus>,
    onPermissionClick: (AppPermission) -> Unit,
    onContinue: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Box(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().height(56.dp),
                ) {
                    Text("WEITER →", fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                }
            }
        },
    ) { padding ->
        LazyVerticalGrid(
            // Hochformat: eine Spalte wie im Beispiel, Querformat: zwei Spalten
            columns = GridCells.Adaptive(minSize = 320.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScreenLabel("Berechtigungen · einmalig")
                    Text("Zugriff erteilen", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Die App benötigt diese Berechtigungen für den Feldeinsatz.\n" +
                            "Alle werden nur für diese App verwendet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(AppPermission.entries, key = { it.name }) { p ->
                PermissionCard(
                    permission = p,
                    status = statuses[p] ?: PermissionStatus.Open,
                    onClick = { onPermissionClick(p) },
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(
    permission: AppPermission,
    status: PermissionStatus,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    AppCard(
        onClick = onClick,
        highlighted = status == PermissionStatus.Granted,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = scheme.surfaceContainerHigh,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(permission.icon, contentDescription = null, tint = scheme.primary)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(permission.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    permission.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
                if (permission.recommended) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "★ EMPFOHLEN",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            when (status) {
                PermissionStatus.Open ->
                    Text("TIPPEN ›", style = MaterialTheme.typography.labelMedium, color = scheme.primary)
                PermissionStatus.NeedsSettings ->
                    Text("EINSTELLUNGEN ›", style = MaterialTheme.typography.labelMedium, color = scheme.primary)
                PermissionStatus.Granted ->
                    Text("ERTEILT ✓", style = MaterialTheme.typography.labelMedium, color = Color(0xFF6FCF97))
            }
        }
    }
}

private fun grantedPermissions(context: Context): Set<AppPermission> =
    AppPermission.entries.filter { it.isGranted(context) }.toSet()

private fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Preview(name = "Hochformat", widthDp = 360, heightDp = 740)
@Composable
private fun PermissionsPortraitPreview() {
    AppTheme {
        PermissionsContent(
            statuses = mapOf(AppPermission.MOTION to PermissionStatus.Granted),
            onPermissionClick = {}, onContinue = {},
        )
    }
}

@Preview(name = "854x480 gemischt", widthDp = 569, heightDp = 320)
@Composable
private fun PermissionsLandscapePreview() {
    AppTheme {
        PermissionsContent(
            statuses = mapOf(
                AppPermission.CAMERA to PermissionStatus.Granted,
                AppPermission.MICROPHONE to PermissionStatus.NeedsSettings,
                AppPermission.MOTION to PermissionStatus.Granted,
            ),
            onPermissionClick = {}, onContinue = {},
        )
    }
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    TODO("Not yet implemented")
}
