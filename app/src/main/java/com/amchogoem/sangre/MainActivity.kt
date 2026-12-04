package com.amchogoem.sangre

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.amchogoem.sangre.data.KonkaniDeck
import com.amchogoem.sangre.data.PreferencesStore
import com.amchogoem.sangre.data.RoundSummary
import com.amchogoem.sangre.data.SalceteDecks
import com.amchogoem.sangre.ui.GameScreen
import com.amchogoem.sangre.ui.HomeScreen
import com.amchogoem.sangre.ui.SummaryScreen
import com.amchogoem.sangre.ui.theme.SangReTheme

private sealed interface Screen {
    data object Home : Screen
    data class Playing(val deck: KonkaniDeck) : Screen
    data class Summary(val summary: RoundSummary) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = PreferencesStore(applicationContext)

        setContent {
            SangReTheme {
                var settings by remember { mutableStateOf(prefs.loadSettings()) }
                var customDecks by remember { mutableStateOf(prefs.loadCustomDecks()) }
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

                val allDecks = remember(customDecks) {
                    SalceteDecks.builtInDecks + customDecks
                }

                when (val screen = currentScreen) {
                    is Screen.Home -> {
                        HomeScreen(
                            decks = allDecks,
                            settings = settings,
                            onSelectDeck = { deck ->
                                currentScreen = Screen.Playing(deck)
                            },
                            onUpdateSettings = { updated ->
                                settings = updated
                                prefs.saveSettings(updated)
                            },
                            onSaveCustomDeck = { deck ->
                                prefs.saveCustomDeck(deck)
                                customDecks = prefs.loadCustomDecks()
                            },
                            onDeleteCustomDeck = { deckId ->
                                prefs.deleteCustomDeck(deckId)
                                customDecks = prefs.loadCustomDecks()
                            }
                        )
                    }

                    is Screen.Playing -> {
                        GameScreen(
                            deck = screen.deck,
                            settings = settings,
                            onFinishRound = { summary ->
                                currentScreen = Screen.Summary(summary)
                            },
                            onCancel = {
                                currentScreen = Screen.Home
                            }
                        )
                    }

                    is Screen.Summary -> {
                        SummaryScreen(
                            summary = screen.summary,
                            onPlayAgain = {
                                currentScreen = Screen.Playing(screen.summary.deck)
                            },
                            onBackToDecks = {
                                currentScreen = Screen.Home
                            }
                        )
                    }
                }
            }
        }
    }
}
