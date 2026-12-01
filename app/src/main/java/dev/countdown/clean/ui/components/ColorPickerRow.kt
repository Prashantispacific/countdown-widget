package dev.countdown.clean.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ColorThemePreset(
    val name: String,
    val cardColor: Int,
    val textColor: Int,
    val accentColor: Int
)

/**
 * Curated using color-theory psychology (calm, focus, warmth, clarity)
 * with high WCAG contrast for legibility on OLED & daylight screens.
 */
val CuratedPresets = listOf(
    ColorThemePreset("Focus", 0xFF0F172A.toInt(), 0xFFF8FAFC.toInt(), 0xFF38BDF8.toInt()),
    ColorThemePreset("Sage", 0xFF0D2622.toInt(), 0xFFECFDF5.toInt(), 0xFF6EE7B7.toInt()),
    ColorThemePreset("Coral", 0xFF27122B.toInt(), 0xFFFFF1F2.toInt(), 0xFFFB7185.toInt()),
    ColorThemePreset("Golden", 0xFF1F160F.toInt(), 0xFFFFFBEB.toInt(), 0xFFFBBF24.toInt()),
    ColorThemePreset("Lavender", 0xFF1B1438.toInt(), 0xFFF5F3FF.toInt(), 0xFFC4B5FD.toInt()),
    ColorThemePreset("Oceanic", 0xFF092230.toInt(), 0xFFECFEFF.toInt(), 0xFF22D3EE.toInt()),
    ColorThemePreset("Obsidian", 0xFF050507.toInt(), 0xFFFAFAFA.toInt(), 0xFFA3E635.toInt()),
    ColorThemePreset("Nordic", 0xFFF8FAFC.toInt(), 0xFF0F172A.toInt(), 0xFF2563EB.toInt()),
    ColorThemePreset("Sand", 0xFFF5F0E6.toInt(), 0xFF1C1917.toInt(), 0xFFEA580C.toInt()),
    ColorThemePreset("Matcha", 0xFFECFDF5.toInt(), 0xFF064E3B.toInt(), 0xFF059669.toInt())
)

@Composable
fun ColorPresetPicker(
    selectedCardColor: Int,
    onSelectPreset: (ColorThemePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeName = CuratedPresets.firstOrNull { it.cardColor == selectedCardColor }?.name

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        ) {
            Text(
                text = if (activeName != null) "Palette • $activeName" else "Palette",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(CuratedPresets) { preset ->
                val isSelected = preset.cardColor == selectedCardColor
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(preset.cardColor))
                        .border(
                            width = if (isSelected) 2.5.dp else 0.8.dp,
                            color = if (isSelected) Color(preset.accentColor) else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                        .clickable { onSelectPreset(preset) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color(preset.accentColor))
                    )
                }
            }
        }
    }
}
