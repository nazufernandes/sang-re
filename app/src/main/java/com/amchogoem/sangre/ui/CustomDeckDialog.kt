package com.amchogoem.sangre.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amchogoem.sangre.data.DeckCategoryIcon
import com.amchogoem.sangre.data.KonkaniCard
import com.amchogoem.sangre.data.KonkaniDeck
import java.util.UUID

@Composable
fun CustomDeckDialog(
    initialDeck: KonkaniDeck? = null,
    onDismiss: () -> Unit,
    onSave: (KonkaniDeck) -> Unit
) {
    var title by remember { mutableStateOf(initialDeck?.title ?: "") }
    var wordsText by remember {
        mutableStateOf(initialDeck?.words?.joinToString("\n") ?: "")
    }

    val parsedWords = remember(wordsText) {
        wordsText
            .split('\n', ',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    val canSave = title.trim().isNotEmpty() && parsedWords.size >= 3

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialDeck == null) "Create Custom Deck" else "Edit Custom Deck",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Deck Name (e.g. Family Inside Jokes)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = wordsText,
                    onValueChange = { wordsText = it },
                    label = { Text("Konkani Words (one per line or comma)") },
                    placeholder = { Text("Kitem re\nXit Kodi\nSusegad") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 220.dp)
                )
                Text(
                    text = "${parsedWords.size} words added (minimum 3)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    onSave(
                        KonkaniDeck(
                            id = initialDeck?.id ?: "custom_${UUID.randomUUID()}",
                            title = title.trim(),
                            subtitle = "Your custom deck",
                            icon = DeckCategoryIcon.CUSTOM,
                            accentHex = 0xFFB84A39,
                            cards = parsedWords.map { KonkaniCard(word = it) },
                            isCustom = true
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
