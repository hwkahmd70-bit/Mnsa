package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.LavenderBorder
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.RoyalPurplePrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Exact 1:1 visual reproduction of the attached Royal Purple & Gold Splash Screen reference
 * featuring the open book & golden star emblem, title, slogan, books/library artwork,
 * Syrian citadel footer silhouette, and live animated progress ring.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    durationMillis: Long = 1500L,
) {
    val scaleAnim = remember { Animatable(0.96f) }
    val alphaAnim = remember { Animatable(0.4f) }

    LaunchedEffect(Unit) {
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            )
        }
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            )
        }
        delay(durationMillis)
        onFinished()
    }

    val appTitleDesc = stringResource(R.string.app_name)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_splash_purple)
    } else {
        null
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalPurpleDeep)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished,
            )
            .testTag("splash_screen"),
    ) {
        val screenHeight = maxHeight

        Box(
            modifier = Modifier
                .fillMaxSize()
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value),
        ) {
            if (LocalInspectionMode.current && previewPainter != null) {
                Image(
                    painter = previewPainter,
                    contentDescription = appTitleDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                AsyncImage(
                    model = R.drawable.img_splash_purple,
                    contentDescription = appTitleDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Semantic marker for the title region (rendered in exact artwork for 1:1 fidelity)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(width = 240.dp, height = 56.dp)
                    .semantics { contentDescription = appTitleDesc }
                    .testTag("splash_screen_title"),
            )

            // Live animated royal purple circular loader matching the reference bottom spinner spot
            CircularProgressIndicator(
                color = RoyalPurplePrimary,
                trackColor = LavenderBorder.copy(alpha = 0.65f),
                strokeWidth = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = screenHeight * 0.80f)
                    .size(38.dp)
                    .background(Color.White.copy(alpha = 0.88f), shape = androidx.compose.foundation.shape.CircleShape),
            )
        }
    }
}
