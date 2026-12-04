package com.amchogoem.sangre.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PreferencesStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): GameSettings {
        return GameSettings(
            roundDurationSeconds = prefs.getInt(KEY_ROUND_DURATION, 60),
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
            tiltEnabled = prefs.getBoolean(KEY_TILT_ENABLED, true),
            showEnglishHelper = prefs.getBoolean(KEY_ENGLISH_HELPER, false)
        )
    }

    fun saveSettings(settings: GameSettings) {
        prefs.edit()
            .putInt(KEY_ROUND_DURATION, settings.roundDurationSeconds)
            .putBoolean(KEY_SOUND_ENABLED, settings.soundEnabled)
            .putBoolean(KEY_TILT_ENABLED, settings.tiltEnabled)
            .putBoolean(KEY_ENGLISH_HELPER, settings.showEnglishHelper)
            .apply()
    }

    fun loadCustomDecks(): List<KonkaniDeck> {
        val raw = prefs.getString(KEY_CUSTOM_DECKS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val wordsArr = obj.getJSONArray("words")
                    val cards = buildList {
                        for (w in 0 until wordsArr.length()) {
                            val word = wordsArr.getString(w).trim()
                            if (word.isNotEmpty()) add(KonkaniCard(word = word))
                        }
                    }
                    if (cards.isNotEmpty()) {
                        add(
                            KonkaniDeck(
                                id = obj.getString("id"),
                                title = obj.getString("title"),
                                subtitle = obj.optString("subtitle", "Your custom deck"),
                                icon = DeckCategoryIcon.CUSTOM,
                                accentHex = obj.optLong("accentHex", 0xFFB45309),
                                cards = cards,
                                isCustom = true
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCustomDeck(deck: KonkaniDeck) {
        val existing = loadCustomDecks().filterNot { it.id == deck.id }
        persistCustomDecks(existing + deck)
    }

    fun deleteCustomDeck(deckId: String) {
        val remaining = loadCustomDecks().filterNot { it.id == deckId }
        persistCustomDecks(remaining)
    }

    private fun persistCustomDecks(decks: List<KonkaniDeck>) {
        val array = JSONArray()
        decks.forEach { deck ->
            val obj = JSONObject().apply {
                put("id", deck.id)
                put("title", deck.title)
                put("subtitle", deck.subtitle)
                put("accentHex", deck.accentHex)
                put("words", JSONArray(deck.words))
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_CUSTOM_DECKS, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "sang_re_prefs"
        private const val KEY_ROUND_DURATION = "round_duration_seconds"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_TILT_ENABLED = "tilt_enabled"
        private const val KEY_ENGLISH_HELPER = "show_english_helper"
        private const val KEY_CUSTOM_DECKS = "custom_decks_json"
    }
}
