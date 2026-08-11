package com.example.snorty

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.snorty.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: SnortyThemeMode,
    accentColor: AccentColor,
    onThemeChange: (SnortyThemeMode) -> Unit,
    onAccentChange: (AccentColor) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToWorkshop: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Theme mode", style = MaterialTheme.typography.bodyLarge)
                    Text("Choose system default, light, or dark", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FilterChip(
                    selected = themeMode == SnortyThemeMode.SYSTEM,
                    onClick = { onThemeChange(SnortyThemeMode.SYSTEM) },
                    label = { Text("System") }
                )
                FilterChip(
                    selected = themeMode == SnortyThemeMode.LIGHT,
                    onClick = { onThemeChange(SnortyThemeMode.LIGHT) },
                    label = { Text("Light") }
                )
                FilterChip(
                    selected = themeMode == SnortyThemeMode.DARK,
                    onClick = { onThemeChange(SnortyThemeMode.DARK) },
                    label = { Text("Dark") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.FormatColorFill, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Accent Color", style = MaterialTheme.typography.bodyLarge)
                    Text("Customize buttons and glowing effects", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            AccentColorSelector(
                selectedColor = accentColor,
                onColorSelected = onAccentChange
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Advanced",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToWorkshop() },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Workshop", style = MaterialTheme.typography.titleMedium)
                        Text("Configure MAC extraction & known Wi-Fi patterns", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun AccentColorSelector(
    selectedColor: AccentColor,
    onColorSelected: (AccentColor) -> Unit
) {
    val colors = listOf(
        Pair(AccentColor.DEFAULT_GREY, md_theme_dark_primary),
        Pair(AccentColor.NEON_GREEN, NeonGreenPrimary),
        Pair(AccentColor.NEON_CYAN, NeonCyanPrimary),
        Pair(AccentColor.NEON_PINK, NeonPinkPrimary),
        Pair(AccentColor.SUNSET_ORANGE, SunsetOrangePrimary)
    )

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(colors) { (accent, colorValue) ->
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colorValue)
                    .clickable { onColorSelected(accent) },
                contentAlignment = Alignment.Center
            ) {
                if (selectedColor == accent) {
                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color.Black)
                }
            }
        }
    }
}
