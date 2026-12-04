package com.amchogoem.sangre.data

enum class DeckCategoryIcon {
    SLANG,
    FOOD,
    PLACES,
    TIATR,
    HOME_ANIMALS,
    CUSTOM
}

data class KonkaniCard(
    val word: String,
    val englishHelper: String = ""
)

data class KonkaniDeck(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: DeckCategoryIcon,
    val accentHex: Long,
    val cards: List<KonkaniCard>,
    val isCustom: Boolean = false
) {
    val words: List<String> get() = cards.map { it.word }
}

data class GameSettings(
    val roundDurationSeconds: Int = 60,
    val soundEnabled: Boolean = true,
    val tiltEnabled: Boolean = true,
    val showEnglishHelper: Boolean = false
)

data class RoundResultItem(
    val word: String,
    val guessed: Boolean
)

data class RoundSummary(
    val deck: KonkaniDeck,
    val results: List<RoundResultItem>
) {
    val score: Int get() = results.count { it.guessed }
    val passedCount: Int get() = results.count { !it.guessed }
}
