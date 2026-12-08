package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.ConfettiOverlay
import com.example.ui.theme.ForgiveGreen
import com.example.ui.theme.ForgiveGreenHighlight
import com.example.ui.theme.RefuseRed

@Composable
fun ForgiveScreen(
    modifier: Modifier = Modifier,
    viewModel: ForgiveViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.background
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = uiState.isForgiven,
                transitionSpec = {
                    (fadeIn(tween(350)) + scaleIn(
                        initialScale = 0.9f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                    )).togetherWith(fadeOut(tween(220)) + scaleOut(targetScale = 0.94f))
                },
                label = "forgive_state_transition"
            ) { forgiven ->
                if (forgiven) {
                    CelebrationContent()
                } else {
                    ApologyContent(
                        noClickCount = uiState.noClickCount,
                        canStillRefuse = uiState.canStillRefuse,
                        onForgiveClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.onForgiveClicked()
                        },
                        onRefuseClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.onRefuseClicked()
                        }
                    )
                }
            }
        }

        if (uiState.isForgiven) {
            ConfettiOverlay(trigger = uiState.confettiBurstTrigger)
        }
    }
}

@Composable
private fun ApologyContent(
    noClickCount: Int,
    canStillRefuse: Boolean,
    onForgiveClick: () -> Unit,
    onRefuseClick: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (canStillRefuse) 1.02f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val greenButtonHeight by animateDpAsState(
        targetValue = when (noClickCount) {
            0 -> 58.dp
            1 -> 76.dp
            2 -> 98.dp
            3 -> 124.dp
            4 -> 154.dp
            5 -> 192.dp
            else -> 248.dp
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "green_height"
    )

    val greenFontSize by animateFloatAsState(
        targetValue = when (noClickCount) {
            0 -> 18f
            1 -> 22f
            2 -> 26f
            3 -> 30f
            4 -> 34f
            5 -> 38f
            else -> 42f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "green_font_size"
    )

    val greenWidthFraction by animateFloatAsState(
        targetValue = (0.76f + noClickCount * 0.04f).coerceAtMost(1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "green_width_fraction"
    )

    val redScale by animateFloatAsState(
        targetValue = (1f - noClickCount * 0.12f).coerceAtLeast(0.42f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "red_scale"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp),
        contentAlignment = Alignment.Center
    ) {
        val compactHeight = maxHeight < 620.dp

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 8.dp,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .widthIn(max = 320.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sorry_cat_1796772959533),
                    contentDescription = stringResource(R.string.cd_sorry_illustration),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compactHeight) 170.dp else 210.dp)
                        .clip(RoundedCornerShape(32.dp))
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.title_forgive_me),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onForgiveClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canStillRefuse) ForgiveGreen else ForgiveGreenHighlight,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(28.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 2.dp
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .testTag("forgive_yes_button")
                    .fillMaxWidth(greenWidthFraction)
                    .height(greenButtonHeight)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
            ) {
                Text(
                    text = stringResource(R.string.btn_yes_forgive),
                    fontFamily = MaterialTheme.typography.labelLarge.fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = greenFontSize.sp,
                    lineHeight = (greenFontSize * 1.18f).sp,
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(
                visible = canStillRefuse,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.2f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onRefuseClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RefuseRed,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 3.dp,
                            pressedElevation = 1.dp
                        ),
                        modifier = Modifier
                            .testTag("forgive_no_button")
                            .graphicsLayer {
                                scaleX = redScale
                                scaleY = redScale
                            }
                    ) {
                        Text(
                            text = stringResource(R.string.btn_no_forgive),
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CelebrationContent() {
    val infiniteTransition = rememberInfiniteTransition(label = "celebrate_bounce")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp,
            border = BorderStroke(2.dp, ForgiveGreen.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 340.dp)
                .graphicsLayer { translationY = floatY }
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_happy_cat_1796772961149),
                contentDescription = stringResource(R.string.cd_happy_illustration),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(36.dp))
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = stringResource(R.string.celebration_title),
            style = MaterialTheme.typography.displaySmall,
            color = ForgiveGreen,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("celebration_title_text")
        )
    }
}
