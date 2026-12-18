package com.sortinghat.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sortinghat.app.audio.PlaybackStage
import com.sortinghat.app.data.FortuneLine
import com.sortinghat.app.ui.theme.HatAmberPlaying
import com.sortinghat.app.ui.theme.HatBackground
import com.sortinghat.app.ui.theme.HatBorder
import com.sortinghat.app.ui.theme.HatGiftBadgeBackground
import com.sortinghat.app.ui.theme.HatGiftBadgeBorder
import com.sortinghat.app.ui.theme.HatGoldBright
import com.sortinghat.app.ui.theme.HatGoldPrimary
import com.sortinghat.app.ui.theme.HatGreenReady
import com.sortinghat.app.ui.theme.HatRedStop
import com.sortinghat.app.ui.theme.HatRedStopHover
import com.sortinghat.app.ui.theme.HatSurface
import com.sortinghat.app.ui.theme.HatSurfaceVariant
import com.sortinghat.app.ui.theme.HatTextMuted
import com.sortinghat.app.ui.theme.HatTextPrimary
import com.sortinghat.app.ui.theme.HatTextSecondary

@Composable
fun SortingHatScreen(
    state: SortingHatUiState,
    onTriggerSort: () -> Unit,
    onStopAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier.fillMaxSize(),
        color = HatBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP BAR
            TopBarSection(
                stage = state.playbackStage,
                isPlaying = state.isPlaying
            )

            // SCROLLABLE BODY (Center Trigger Button + Fortune Display)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // 2. GIANT TRIGGER AREA
                GiantTriggerButton(
                    isPlaying = state.isPlaying,
                    stage = state.playbackStage,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTriggerSort()
                    }
                )

                Spacer(modifier = Modifier.height(28.dp))

                // 3. CURRENT FORTUNE DISPLAY CARD
                FortuneDisplayCard(
                    fortune = state.currentFortune,
                    stage = state.playbackStage
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // 4. BOTTOM BAR: EMERGENCY CONTROLS & STATS
            BottomBarSection(
                sortCount = state.sortCount,
                giftCount = state.giftCount,
                isPlaying = state.isPlaying,
                onStop = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onStopAudio()
                }
            )
        }
    }
}

/**
 * Top bar with title and active status dot + badge in Turkish.
 */
@Composable
private fun TopBarSection(
    stage: PlaybackStage,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(HatSurface)
            .border(BorderStroke(1.dp, HatBorder), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = HatGoldBright,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Seçmen Şapka",
                color = HatTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }

        // Status Capsule
        StatusIndicatorCapsule(
            isPlaying = isPlaying,
            stage = stage
        )
    }
}

/**
 * Live status capsule: Green = Hazır, Yellow/Amber pulsing = Çalıyor / Stage.
 */
@Composable
private fun StatusIndicatorCapsule(
    isPlaying: Boolean,
    stage: PlaybackStage
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_status")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val dotColor = if (isPlaying) HatAmberPlaying else HatGreenReady
    val statusText = when (stage) {
        PlaybackStage.IDLE -> "Hazır"
        PlaybackStage.SUSPENSE -> "Gerilim..."
        PlaybackStage.VOICE_LINE -> "Replik..."
        PlaybackStage.FANFARE -> "Fanfar! 🎁"
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(dotColor.copy(alpha = 0.15f))
            .border(BorderStroke(1.dp, dotColor.copy(alpha = 0.4f)), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(if (isPlaying) pulseAlpha else 1.0f)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = statusText,
            color = dotColor,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
        )
    }
}

/**
 * Massive center button labeled "KADERİ SEÇ" with high contrast and pulsing visual feedback.
 */
@Composable
private fun GiantTriggerButton(
    isPlaying: Boolean,
    stage: PlaybackStage,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_button")

    val haloScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_scale"
    )

    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(240.dp)
            .padding(8.dp)
    ) {
        // Outer pulsing aura when playing or idle
        if (isPlaying) {
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .scale(haloScale)
                    .alpha(haloAlpha)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(HatGoldBright, Color.Transparent)
                        )
                    )
            )
        }

        // Main Giant Trigger Circle
        val buttonGradient = if (isPlaying) {
            Brush.verticalGradient(
                colors = listOf(Color(0xFF5A4315), Color(0xFF352608))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(HatGoldBright, HatGoldPrimary)
            )
        }

        val buttonBorderColor = if (isPlaying) HatAmberPlaying else HatGoldBright

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(200.dp)
                .shadow(
                    elevation = if (isPlaying) 4.dp else 16.dp,
                    shape = CircleShape,
                    ambientColor = HatGoldPrimary,
                    spotColor = HatGoldBright
                )
                .clip(CircleShape)
                .background(buttonGradient)
                .border(BorderStroke(3.dp, buttonBorderColor), CircleShape)
                .clickable(
                    enabled = !isPlaying,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isPlaying) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = HatGoldBright,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "SEÇİLİYOR...",
                        color = HatGoldBright,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        letterSpacing = 1.2.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stage.turkishLabel,
                        color = HatTextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = HatBackground,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "KADERİ SEÇ",
                        color = HatBackground,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "ŞAPKAYI ÇALIŞTIR",
                        color = Color(0xFF3E2802),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

/**
 * Card displaying the selected fortune line, gift badge, and audio resource key.
 */
@Composable
private fun FortuneDisplayCard(
    fortune: FortuneLine?,
    stage: PlaybackStage,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = HatSurface),
        border = BorderStroke(
            1.5.dp,
            if (fortune?.isGift == true) HatGiftBadgeBorder else HatBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row: Card Title & Gift Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Son Çekilen Replik",
                    color = HatTextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                if (fortune?.isGift == true) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(HatGiftBadgeBackground)
                            .border(BorderStroke(1.dp, HatGiftBadgeBorder), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "HEDİYE KAZANDI! 🎁",
                            color = HatGoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Text Body
            if (fortune != null) {
                Text(
                    text = "\"${fortune.text}\"",
                    color = if (fortune.isGift) HatGoldBright else HatTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Metadata Pill: Resource Name & Weight
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(HatSurfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ses: ${fortune.audioResName}.mp3",
                        color = HatTextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "•",
                        color = HatTextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ağırlık: ${fortune.weight}",
                        color = HatTextSecondary,
                        fontSize = 11.sp
                    )
                }
            } else {
                // Empty state before first trigger
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = HatTextMuted,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Henüz replik seçilmedi.\nŞapkayı çalıştırmak için 'KADERİ SEÇ' butonuna veya cihazın ses kısma tuşuna basın.",
                        color = HatTextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Bottom bar with red Stop button, session statistics counter, and pocket trigger hint.
 */
@Composable
private fun BottomBarSection(
    sortCount: Int,
    giftCount: Int,
    isPlaying: Boolean,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Session Counter Chip
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(HatSurface)
                .border(BorderStroke(1.dp, HatBorder), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Toplam Seçim: ",
                color = HatTextSecondary,
                fontSize = 13.sp
            )
            Text(
                text = "$sortCount",
                color = HatTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = "   |   🎁 Hediye: ",
                color = HatTextSecondary,
                fontSize = 13.sp
            )
            Text(
                text = "$giftCount",
                color = HatGoldBright,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Red Stop Button
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(HatRedStop)
                .clickable(onClick = onStop)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DURDUR",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    letterSpacing = 1.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Secret Mode Hint
        Text(
            text = "💡 Gizli Mod: Ses kısma tuşuna basarak cebinizden çalıştırabilirsiniz.",
            color = HatTextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}
