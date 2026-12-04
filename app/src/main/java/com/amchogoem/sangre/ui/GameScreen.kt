package com.amchogoem.sangre.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amchogoem.sangre.data.GameSettings
import com.amchogoem.sangre.data.KonkaniCard
import com.amchogoem.sangre.data.KonkaniDeck
import com.amchogoem.sangre.data.RoundResultItem
import com.amchogoem.sangre.data.RoundSummary
import com.amchogoem.sangre.sensor.SoundFeedback
import com.amchogoem.sangre.sensor.TiltAction
import com.amchogoem.sangre.sensor.TiltDetector
import com.amchogoem.sangre.ui.theme.CorrectGreen
import com.amchogoem.sangre.ui.theme.NightBg
import com.amchogoem.sangre.ui.theme.PassAmber
import com.amchogoem.sangre.ui.theme.SunsetGold
import com.amchogoem.sangre.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class GamePhase {
    COUNTDOWN,
    PLAYING
}

private enum class FlashState {
    NONE,
    CORRECT,
    PASS
}

@Composable
fun GameScreen(
    deck: KonkaniDeck,
    settings: GameSettings,
    onFinishRound: (RoundSummary) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    val soundFeedback = remember { SoundFeedback(context) }

    // Lock landscape & keep screen on while playing
    DisposableEffect(Unit) {
        val originalOrientation = activity?.requestedOrientation
            ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            soundFeedback.release()
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.requestedOrientation = originalOrientation
        }
    }

    BackHandler(onBack = onCancel)

    var phase by remember { mutableStateOf(GamePhase.COUNTDOWN) }
    var countdown by remember { mutableIntStateOf(3) }
    var timeLeft by remember { mutableIntStateOf(settings.roundDurationSeconds) }
    var flashState by remember { mutableStateOf(FlashState.NONE) }
    var isTransitioningCard by remember { mutableStateOf(false) }

    val shuffledQueue = remember(deck.id) { deck.cards.shuffled().toMutableList() }
    var currentIndex by remember { mutableIntStateOf(0) }
    val results = remember { mutableStateListOf<RoundResultItem>() }

    fun currentCard(): KonkaniCard {
        if (shuffledQueue.isEmpty()) return KonkaniCard("")
        return shuffledQueue[currentIndex % shuffledQueue.size]
    }

    fun advanceCard(guessed: Boolean) {
        if (phase != GamePhase.PLAYING || isTransitioningCard) return
        isTransitioningCard = true

        val card = currentCard()
        results.add(RoundResultItem(word = card.word, guessed = guessed))

        if (guessed) {
            soundFeedback.playCorrect(settings.soundEnabled)
            flashState = FlashState.CORRECT
        } else {
            soundFeedback.playPass(settings.soundEnabled)
            flashState = FlashState.PASS
        }

        scope.launch {
            delay(450L)
            currentIndex += 1
            if (currentIndex >= shuffledQueue.size) {
                shuffledQueue.shuffle()
                currentIndex = 0
            }
            flashState = FlashState.NONE
            isTransitioningCard = false
        }
    }

    // Countdown timer (3 -> 2 -> 1 -> Start)
    LaunchedEffect(phase) {
        if (phase == GamePhase.COUNTDOWN) {
            for (tick in 3 downTo 1) {
                countdown = tick
                soundFeedback.playCountdownTick(settings.soundEnabled)
                delay(1000L)
            }
            soundFeedback.playGo(settings.soundEnabled)
            phase = GamePhase.PLAYING
        }
    }

    // Round timer
    LaunchedEffect(phase) {
        if (phase == GamePhase.PLAYING) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft -= 1
            }
            soundFeedback.playTimeUp(settings.soundEnabled)
            onFinishRound(RoundSummary(deck = deck, results = results.toList()))
        }
    }

    // Forehead tilt sensor
    val tiltDetector = remember(settings.tiltEnabled) {
        TiltDetector(context) { action ->
            when (action) {
                TiltAction.CORRECT -> advanceCard(guessed = true)
                TiltAction.PASS -> advanceCard(guessed = false)
            }
        }
    }

    DisposableEffect(phase, settings.tiltEnabled) {
        if (phase == GamePhase.PLAYING && settings.tiltEnabled && tiltDetector.isSensorAvailable) {
            tiltDetector.start()
        }
        onDispose {
            tiltDetector.stop()
        }
    }

    val targetBg = when (flashState) {
        FlashState.CORRECT -> CorrectGreen
        FlashState.PASS -> PassAmber
        FlashState.NONE -> Color(deck.accentHex)
    }
    val animatedBg by animateColorAsState(targetValue = targetBg, label = "cardBg")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (phase == GamePhase.COUNTDOWN) NightBg else animatedBg)
            .systemBarsPadding()
    ) {
        if (phase == GamePhase.COUNTDOWN) {
            IconButton(
                onClick = onCancel,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = TextPrimary)
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Hold on your forehead!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = SunsetGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = deck.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = countdown.toString(),
                    fontSize = 96.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            }
        } else {
            // Tap fallback zones: Left = Pass, Right = Got It
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { advanceCard(guessed = false) }
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { advanceCard(guessed = true) }
                )
            }

            // Top HUD
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Rounded.Close, contentDescription = "Quit", tint = Color.White)
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.28f)
                    ) {
                        Text(
                            text = "${timeLeft}s",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.28f)
                    ) {
                        Text(
                            text = "Score: ${results.count { it.guessed }}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = {
                        (timeLeft.toFloat() / settings.roundDurationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
            }

            // Main Word / Flash Status + Optional English Helper
            val card = currentCard()
            val displayText = when (flashState) {
                FlashState.CORRECT -> "GOT IT!"
                FlashState.PASS -> "PASS"
                FlashState.NONE -> card.word
            }
            val fontSize = when {
                displayText.length <= 8 -> 72.sp
                displayText.length <= 15 -> 54.sp
                else -> 42.sp
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = displayText,
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.15f,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                if (flashState == FlashState.NONE &&
                    settings.showEnglishHelper &&
                    card.englishHelper.isNotEmpty()
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = card.englishHelper,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Subtle tap hints at bottom
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tap Left / Tilt Up: Pass",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Text(
                    text = "Tap Right / Tilt Down: Got It",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }
    }
}
