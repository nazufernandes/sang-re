package com.amchogoem.sangre.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amchogoem.sangre.data.DeckCategoryIcon
import com.amchogoem.sangre.data.GameSettings
import com.amchogoem.sangre.data.KonkaniDeck
import com.amchogoem.sangre.ui.theme.NightBg
import com.amchogoem.sangre.ui.theme.NightCard
import com.amchogoem.sangre.ui.theme.NightSurface
import com.amchogoem.sangre.ui.theme.SunsetGold
import com.amchogoem.sangre.ui.theme.TextMuted
import com.amchogoem.sangre.ui.theme.TextPrimary

@Composable
fun HomeScreen(
    decks: List<KonkaniDeck>,
    settings: GameSettings,
    onSelectDeck: (KonkaniDeck) -> Unit,
    onUpdateSettings: (GameSettings) -> Unit,
    onSaveCustomDeck: (KonkaniDeck) -> Unit,
    onDeleteCustomDeck: (String) -> Unit
) {
    var showSettings by remember { mutableStateOf(false) }
    var editingDeck by remember { mutableStateOf<KonkaniDeck?>(null) }
    var showCreateDeck by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = NightBg,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDeck = true },
                containerColor = SunsetGold,
                contentColor = Color(0xFF1E1400),
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("New Deck", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF121C36), NightBg, NightBg)
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sang Re!",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Goan Konkani Charades • Hold on forehead & tilt",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = NightCard,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        IconButton(onClick = { showSettings = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = TextPrimary
                            )
                        }
                    }
                }

                // Quick Play Surprise Deck Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NightSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            decks.randomOrNull()?.let(onSelectDeck)
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = null,
                                tint = SunsetGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Quick Play Random Deck",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${settings.roundDurationSeconds}s round • Tilt Down = Got It, Up = Pass",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Quick Play",
                            tint = SunsetGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Full-width vibrant gradient deck tiles
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(decks, key = { it.id }) { deck ->
                        VibrantDeckTile(
                            deck = deck,
                            onClick = { onSelectDeck(deck) },
                            onEdit = if (deck.isCustom) {
                                { editingDeck = deck }
                            } else null,
                            onDelete = if (deck.isCustom) {
                                { onDeleteCustomDeck(deck.id) }
                            } else null
                        )
                    }
                }
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            settings = settings,
            onDismiss = { showSettings = false },
            onUpdate = onUpdateSettings
        )
    }

    if (showCreateDeck) {
        CustomDeckDialog(
            onDismiss = { showCreateDeck = false },
            onSave = {
                onSaveCustomDeck(it)
                showCreateDeck = false
            }
        )
    }

    editingDeck?.let { deck ->
        CustomDeckDialog(
            initialDeck = deck,
            onDismiss = { editingDeck = null },
            onSave = {
                onSaveCustomDeck(it)
                editingDeck = null
            }
        )
    }
}

@Composable
private fun VibrantDeckTile(
    deck: KonkaniDeck,
    onClick: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val gradient = gradientForDeck(deck)
    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(116.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(gradient))
        ) {
            // Subtle large decorative watermark icon
            Icon(
                imageVector = iconForCategory(deck.icon),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.13f),
                modifier = Modifier
                    .size(110.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = (-10).dp, y = 10.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = iconForCategory(deck.icon),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = deck.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = deck.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "${deck.words.size} cards",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                if (deck.isCustom && onEdit != null && onDelete != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Deck",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete Deck",
                                tint = Color.White
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.24f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsDialog(
    settings: GameSettings,
    onDismiss: () -> Unit,
    onUpdate: (GameSettings) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Game Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Round Timer",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 60, 90).forEach { seconds ->
                            FilterChip(
                                selected = settings.roundDurationSeconds == seconds,
                                onClick = {
                                    onUpdate(settings.copy(roundDurationSeconds = seconds))
                                },
                                label = { Text("${seconds}s") }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sound Effects", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = settings.soundEnabled,
                        onCheckedChange = { onUpdate(settings.copy(soundEnabled = it)) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Forehead Tilt Controls", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "Tap left/right always works as backup",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.tiltEnabled,
                        onCheckedChange = { onUpdate(settings.copy(tiltEnabled = it)) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("English Helpers", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "Show English meaning below the Konkani word",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.showEnglishHelper,
                        onCheckedChange = { onUpdate(settings.copy(showEnglishHelper = it)) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

private fun gradientForDeck(deck: KonkaniDeck): List<Color> = when (deck.icon) {
    DeckCategoryIcon.FOOD -> listOf(Color(0xFFC2410C), Color(0xFFF59E0B))
    DeckCategoryIcon.PLACES -> listOf(Color(0xFF0F766E), Color(0xFF14B8A6))
    DeckCategoryIcon.TIATR -> listOf(Color(0xFF6D28D9), Color(0xFFEC4899))
    DeckCategoryIcon.HOME_ANIMALS -> listOf(Color(0xFF1D4ED8), Color(0xFF38BDF8))
    DeckCategoryIcon.SLANG -> listOf(Color(0xFFBE123C), Color(0xFFFB7185))
    DeckCategoryIcon.CUSTOM -> listOf(Color(0xFFB45309), Color(0xFFFBBF24))
}

private fun iconForCategory(icon: DeckCategoryIcon): ImageVector = when (icon) {
    DeckCategoryIcon.SLANG -> Icons.Rounded.ChatBubbleOutline
    DeckCategoryIcon.FOOD -> Icons.Rounded.Restaurant
    DeckCategoryIcon.PLACES -> Icons.Rounded.LocationOn
    DeckCategoryIcon.TIATR -> Icons.Rounded.MusicNote
    DeckCategoryIcon.HOME_ANIMALS -> Icons.Rounded.Pets
    DeckCategoryIcon.CUSTOM -> Icons.Rounded.Star
}
