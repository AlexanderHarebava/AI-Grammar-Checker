package com.example.aigrammarchecker.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aigrammarchecker.data.DiffPart
import com.example.aigrammarchecker.ui.ViewMode
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import com.example.aigrammarchecker.R


private const val DEMO_CYCLE_MS = 4600

@Composable
fun ProofDemo() {
    val prefix = stringResource(R.string.demo_prefix)
    val wrong = stringResource(R.string.demo_wrong)
    val fixed = stringResource(R.string.demo_fixed)
    val tagline = stringResource(R.string.demo_tagline)

    val transition = rememberInfiniteTransition(label = "proof_demo")

    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(DEMO_CYCLE_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "proof_demo_progress"
    )


    val toFixed = FastOutSlowInEasing.transform(
        ((progress - 0.12f) / 0.30f).coerceIn(0f, 1f)
    )

    val toOriginal = FastOutSlowInEasing.transform(
        ((progress - 0.82f) / 0.18f).coerceIn(0f, 1f)
    )

    val wrongAlpha = when {
        progress < 0.12f -> 1f
        progress < 0.42f -> 1f - toFixed
        progress < 0.82f -> 0f
        else -> toOriginal
    }

    val fixedAlpha = when {
        progress < 0.12f -> 0f
        progress < 0.42f -> toFixed
        progress < 0.82f -> 1f
        else -> 1f - toOriginal
    }

    Column(Modifier.padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = prefix,
                style = MaterialTheme.typography.headlineMedium

            )



            Box {
                Text(
                    text = " $wrong",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.alpha(wrongAlpha)
                )

                Text(
                    text = fixed,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.alpha(fixedAlpha)

                )
            }
        }

        Text(
            text = tagline,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}



@Composable
fun DotsLoader(label: String = stringResource(R.string.loader_label)) {
    val transition = rememberInfiniteTransition(label = "load")
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { i ->
                val bounce by transition.animateFloat(
                    initialValue = 0f, targetValue = 1f,
                    animationSpec = infiniteRepeatable(tween(480, delayMillis = i * 140), RepeatMode.Reverse),
                    label = "dot$i"
                )
                Box(
                    Modifier
                        .size(10.dp)
                        .offset(y = (-8).dp * bounce)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}


@Composable
fun Segmented(selected: ViewMode, onSelect: (ViewMode) -> Unit) {
    val items = listOf(
        ViewMode.CHANGES to stringResource(R.string.mode_changes),
        ViewMode.CLEAN to stringResource(R.string.mode_clean),
        ViewMode.ORIGINAL to stringResource(R.string.mode_original)
    )
    val selectedIndex = items.indexOfFirst { it.first == selected }
    val offset by androidx.compose.animation.core.animateDpAsState(
        targetValue = (selectedIndex * 108).dp, label = "segment"
    )
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Box(
                Modifier
                    .offset(x = 4.dp + offset)
                    .padding(vertical = 4.dp)
                    .width(104.dp)
                    .height(32.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(9.dp))
            )
            Row(Modifier.fillMaxWidth()) {
                items.forEach { (mode, title) ->
                    Box(
                        Modifier.weight(1f).height(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (mode == selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .clickable { onSelect(mode) }
                        )

                    }
                }
            }
        }
    }
}


@Composable
fun DiffText(parts: List<DiffPart>, modifier: Modifier = Modifier) {
    val red = MaterialTheme.colorScheme.error
    val green = MaterialTheme.colorScheme.secondary
    val text = remember(parts) {
        buildAnnotatedString {
            parts.forEach { p ->
                when (p) {
                    is DiffPart.Same -> append(p.text)
                    is DiffPart.Removed -> withStyle(
                        SpanStyle(color = red.copy(alpha = 0.75f), textDecoration = TextDecoration.LineThrough)
                    ) { append(p.text) }
                    is DiffPart.Added -> withStyle(
                        SpanStyle(color = green, fontWeight = FontWeight.SemiBold,
                            background = green.copy(alpha = 0.12f))
                    ) { append(p.text) }
                }
            }
        }
    }
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = FontFamily.Serif, fontSize = 17.sp, lineHeight = 28.sp
        )
    )
}