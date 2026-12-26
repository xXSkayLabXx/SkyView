package com.example.skyview.presentation.launch

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.skyview.R
import com.example.skyview.presentation.components.WeatherMark
import com.example.skyview.presentation.theme.SkyViewTheme

@Composable
internal fun LaunchScreen(progress: Float) {
    val reveal = FastOutSlowInEasing.transform((progress / 0.75f).coerceIn(0f, 1f))
    SkyLayout(
        artwork = {
            WeatherMark(Modifier.size(168.dp).graphicsLayer {
                alpha = 0.35f + reveal * 0.65f
                scaleX = 0.8f + reveal * 0.2f
                scaleY = scaleX
                translationY = (1f - reveal) * 20.dp.toPx()
            })
        },
        content = {
            Brand(Modifier.graphicsLayer { alpha = ((progress - 0.2f) * 2f).coerceIn(0f, 1f) })
        }
    )
}

@Composable
private fun Brand(modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.app_name),
        modifier = modifier,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        style = MaterialTheme.typography.displayMedium,
        textAlign = TextAlign.Center
    )
}

@Composable
internal fun MainScreen() {
    val colors = MaterialTheme.colorScheme
    SkyLayout(
        artwork = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                WeatherMark(Modifier.size(124.dp))
                Brand()
            }
        },
        content = {
            Surface(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Column(
                    Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        stringResource(R.string.empty_title),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        stringResource(R.string.empty_hint),
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    )
}

@Composable
private fun SkyLayout(artwork: @Composable () -> Unit, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val sky = Brush.verticalGradient(listOf(colors.primaryContainer, colors.background))
    BoxWithConstraints(
        Modifier.fillMaxSize().background(sky)
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        val scrollable = Modifier.widthIn(max = 900.dp).fillMaxWidth()
            .verticalScroll(rememberScrollState())
        if (maxWidth > maxHeight) {
            Row(
                scrollable,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { artwork() }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { content() }
            }
        } else {
            Column(
                scrollable,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                artwork()
                content()
            }
        }
    }
}

@Preview
@Composable
private fun LightLaunchPreview() {
    SkyViewTheme(dark = false) { LaunchScreen(1f) }
}

@Preview(widthDp = 720, heightDp = 360)
@Composable
private fun DarkMainPreview() {
    SkyViewTheme(dark = true) { MainScreen() }
}
