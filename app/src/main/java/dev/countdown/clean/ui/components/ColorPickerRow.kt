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

val CuratedPresets = listOf(
    ColorThemePreset("Midnight", 0xFF0F172A.toInt(), 0xFFF8FAFC.toInt(), 0xFF38BDF8.toInt()),
    ColorThemePreset("Indigo", 0xFF1E1B4B.toInt(), 0xFFEEF2FF.toInt(), 0xFFA5B4FC.toInt()),
    ColorThemePreset("Emerald", 0xFF064E3B.toInt(), 0xFFECFDF5.toInt(), 0xFF34D399.toInt()),
    ColorThemePreset("Crimson", 0xFF450A0A.toInt(), 0xFFFEF2F2.toInt(), 0xFFFB7185.toInt()),
    ColorThemePreset("Amber", 0xFF451A03.toInt(), 0xFFFFFBEB.toInt(), 0xFFFBBF24.toInt()),
    ColorThemePreset("Obsidian", 0xFF09090B.toInt(), 0xFFFAFAFA.toInt(), 0xFFE4E4E7.toInt()),
    ColorThemePreset("Cloud", 0xFFF8FAFC.toInt(), 0xFF0F172A.toInt(), 0xFF0284C7.toInt()),
    ColorThemePreset("Blossom", 0xFFFDF2F8.toInt(), 0xFF500724.toInt(), 0xFFDB2777.toInt())
)

@Composable
fun ColorPresetPicker(
    selectedCardColor: Int,
    onSelectPreset: (ColorThemePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Palette",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp)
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
