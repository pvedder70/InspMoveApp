package de.inspectius.move.ui.permission

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import de.inspectius.move.ui.items.ItemListViewModel
import de.inspectius.move.ui.theme.AppCard

/** Ein Bereich, der gescannt werden kann. [done] färbt die Kachel amber und zeigt "Erledigt". */
data class InspectionArea(
    val id: String,
    val emoji: String,
    val title: String,
    val done: Boolean = false,
)

/** Die Bereiche aus dem Beispielbild. Im Bild sind weitere unterhalb von "Küche" möglich. */
val defaultAreas = listOf(
    InspectionArea("fassade_strasse", "🏠", "Fassade Straßenseite"),
    InspectionArea("fassade_seiten", "🏠", "Fassade Seiten"),
    InspectionArea("dach", "🏡", "Dachbereich"),
    InspectionArea("eingang", "🚪", "Hauseingang"),
    InspectionArea("garten", "🌿", "Garten/Grundstück"),
    InspectionArea("garage", "🚗", "Garage/Stellplatz"),
    InspectionArea("wohnzimmer", "🛋️", "Wohnzimmer"),
    InspectionArea("kueche", "🍳", "Küche"),
)

/**
 * Zustandslos: Die Liste und der "erledigt"-Status kommen von außen (ViewModel).
 * Adaptives Raster: im Hochformat 2 Spalten, im Querformat (854x480) entsprechend mehr.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AreaSelectionScreen(
    areas: List<InspectionArea>,
    onAreaClick: (InspectionArea) -> Unit,
    onBack: () -> Unit,
    vm: ItemListViewModel = hiltViewModel(),
) {
    // Bei nur 480 px Höhe: Leiste blendet sich beim Scrollen aus
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                title = "Bereich wählen",
                onBack = onBack,
                onLogout = vm::logout,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                InfoCard()
            }
            items(areas, key = { it.id }) { area ->
                AreaTile(area = area, onClick = { onAreaClick(area) })
            }
        }
    }
}

@Composable
private fun InfoCard() {
    val amber = MaterialTheme.colorScheme.primary
    AppCard(Modifier.fillMaxWidth()) {
        Text(
            text = buildAnnotatedString {
                append("Mit einem Bereich beginnen und Fotos aufnehmen. ")
                withStyle(SpanStyle(color = amber, fontWeight = FontWeight.Bold)) {
                    append("KI-Analyse ist jederzeit möglich.")
                }
                append(" Wenn alle Bereiche erledigt sind, werden die Daten übertragen.")
            },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
private fun AreaTile(area: InspectionArea, onClick: () -> Unit) {
    AppCard(
        onClick = onClick,
        highlighted = area.done,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = 128.dp).padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(area.emoji, fontSize = 32.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                area.title,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            if (area.done) {
                Text(
                    "Erledigt ✓",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Text(
                    "Tippen zum Scannen",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }
        }
    }
}

@Preview(name = "Hochformat", widthDp = 360, heightDp = 740)
@Composable
private fun AreaSelectionPortraitPreview() {
    AppTheme { AreaSelectionScreen(areas = defaultAreas, onAreaClick = {}, onBack = {}) }
}

@Preview(name = "854x480 mit erledigtem Bereich", widthDp = 569, heightDp = 320)
@Composable
private fun AreaSelectionLandscapePreview() {
    AppTheme {
        AreaSelectionScreen(
            areas = defaultAreas.mapIndexed { i, a -> if (i == 0) a.copy(done = true) else a },
            onAreaClick = {},
            onBack = {},

        )
    }
}



/*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.inspectius.move.ui.theme.AppCard
import de.inspectius.move.ui.theme.AppTheme
import de.inspectius.move.ui.theme.ScreenLabel

/** Ein Bereich, der gescannt werden kann. [done] färbt die Kachel amber und zeigt "Erledigt". */
data class InspectionArea(
    val id: String,
    val emoji: String,
    val title: String,
    val done: Boolean = false,
)

/** Die Bereiche aus dem Beispielbild. Im Bild sind weitere unterhalb von "Küche" möglich. */
val defaultAreas = listOf(
    InspectionArea("fassade_strasse", "🏠", "Fassade Straßenseite"),
    InspectionArea("fassade_seiten", "🏠", "Fassade Seiten"),
    InspectionArea("dach", "🏡", "Dachbereich"),
    InspectionArea("eingang", "🚪", "Hauseingang"),
    InspectionArea("garten", "🌿", "Garten/Grundstück"),
    InspectionArea("garage", "🚗", "Garage/Stellplatz"),
    InspectionArea("wohnzimmer", "🛋️", "Wohnzimmer"),
    InspectionArea("kueche", "🍳", "Küche"),
)

/**
 * Zustandslos: Die Liste und der "erledigt"-Status kommen von außen (ViewModel).
 * Adaptives Raster: im Hochformat 2 Spalten, im Querformat (854x480) entsprechend mehr.
 */
@Composable
fun AreaSelectionScreen(
    areas: List<InspectionArea>,
    onAreaClick: (InspectionArea) -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ScreenLabel("Bereich wählen")
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                InfoCard()
            }
            items(areas, key = { it.id }) { area ->
                AreaTile(area = area, onClick = { onAreaClick(area) })
            }
        }
    }
}

@Composable
private fun InfoCard() {
    val amber = MaterialTheme.colorScheme.primary
    AppCard(Modifier.fillMaxWidth()) {
        Text(
            text = buildAnnotatedString {
                append("Mit einem Bereich beginnen und Fotos aufnehmen. ")
                withStyle(SpanStyle(color = amber, fontWeight = FontWeight.Bold)) {
                    append("KI-Analyse ist jederzeit möglich.")
                }
                append(" Wenn alle Bereiche erledigt sind, werden die Daten übertragen.")
            },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
private fun AreaTile(area: InspectionArea, onClick: () -> Unit) {
    AppCard(
        onClick = onClick,
        highlighted = area.done,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = 128.dp).padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(area.emoji, fontSize = 32.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                area.title,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            if (area.done) {
                Text(
                    "Erledigt ✓",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Text(
                    "Tippen zum Scannen",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }
        }
    }
}

@Preview(name = "Hochformat", widthDp = 360, heightDp = 740)
@Composable
private fun AreaSelectionPortraitPreview() {
    AppTheme { AreaSelectionScreen(areas = defaultAreas, onAreaClick = {}) }
}

@Preview(name = "854x480 mit erledigtem Bereich", widthDp = 569, heightDp = 320)
@Composable
private fun AreaSelectionLandscapePreview() {
    AppTheme {
        AreaSelectionScreen(
            areas = defaultAreas.mapIndexed { i, a -> if (i == 0) a.copy(done = true) else a },
            onAreaClick = {},
        )
    }
}
*/