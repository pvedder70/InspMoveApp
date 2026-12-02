package de.inspectius.move.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Dunkles Design mit Amber-Akzent, abgeleitet aus den Beispielbildern.
 * Die Farbwerte sind nach Augenmaß aus den Screenshots geschätzt, nicht exakt gemessen.
 * Bewusst nur Dark: für den Feldeinsatz gedacht, es gibt kein Light-Schema.
 */
private val Amber = Color(0xFFF0A81E)

private val AppDarkColors = darkColorScheme(
    primary = Amber,
    onPrimary = Color(0xFF1A1200),
    primaryContainer = Color(0xFF2A2110),
    onPrimaryContainer = Color(0xFFFFD98A),
    secondary = Color(0xFFC9A55A),
    tertiary = Color(0xFFC77D0A),
    background = Color(0xFF0C0C0C),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF1B1B1B),
    onSurfaceVariant = Color(0xFFA3A3A3),
    surfaceContainerLow = Color(0xFF161616),
    surfaceContainer = Color(0xFF1A1A1A),
    surfaceContainerHigh = Color(0xFF202020),
    outline = Color(0xFF3A3A3A),
    outlineVariant = Color(0xFF262626),
    error = Color(0xFFFF6B5E),
    errorContainer = Color(0xFF3A1512),
    onErrorContainer = Color(0xFFFFB4AA),
)

/**
 * Schriften: Die Vorlage nutzt eine breite Display-Schrift und eine Monospace-Schrift.
 * Hier stehen System-Schriften als Platzhalter. Eigene Schriften (z. B. über Google Fonts
 * "Downloadable Fonts") müssen von dir eingebunden werden, ich kenne die Originalschriften nicht.
 */
private val Display = FontFamily.SansSerif
private val Mono = FontFamily.Monospace

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontFamily = Display, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 34.sp),
    headlineSmall = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 18.sp),
    bodyMedium = TextStyle(fontFamily = Display, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Display, fontSize = 12.sp, lineHeight = 16.sp),
    labelMedium = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp),
    labelSmall = TextStyle(fontFamily = Mono, fontSize = 11.sp, letterSpacing = 1.sp),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppDarkColors, typography = AppTypography, content = content)
}

/** Kleine Kopfzeile in Großbuchstaben, z. B. "BEREICH WÄHLEN" oder "BERECHTIGUNGEN · EINMALIG". */
@Composable
fun ScreenLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Dunkle Karte mit feinem Rand. Mit [onClick] ist sie antippbar, mit [highlighted] amber umrandet. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    highlighted: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val border = BorderStroke(
        1.dp,
        if (highlighted) scheme.primary.copy(alpha = 0.6f) else scheme.outlineVariant,
    )
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = scheme.surfaceContainerLow,
            border = border,
            content = content,
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = scheme.surfaceContainerLow,
            border = border,
            content = content,
        )
    }
}
