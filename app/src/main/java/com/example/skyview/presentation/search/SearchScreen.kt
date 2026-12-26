package com.example.skyview.presentation.search

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.skyview.R
import com.example.skyview.domain.Location
import com.example.skyview.presentation.components.NetworkErrorCard
import com.example.skyview.presentation.components.WeatherMark
import com.example.skyview.presentation.theme.SkyViewTheme

@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onSelect: (Location) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.background)))
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)),
        contentAlignment = Alignment.TopCenter
    ) {
        val landscape = maxWidth > maxHeight
        val pane = Modifier.widthIn(max = if (landscape) 1040.dp else 600.dp)
            .fillMaxSize().imePadding().padding(horizontal = 20.dp)
        if (landscape) {
            Row(pane, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                SearchHeader(state.query, onQueryChange, Modifier.weight(1f).fillMaxHeight())
                SearchContent(state.status, onRetry, onSelect, Modifier.weight(1.2f).fillMaxHeight())
            }
        } else {
            BoxWithConstraints(pane) {
                val headerLimit = maxHeight * 0.5f
                Column {
                    SearchHeader(state.query, onQueryChange, Modifier.heightIn(max = headerLimit))
                    SearchContent(state.status, onRetry, onSelect, Modifier.weight(1f).fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun SearchHeader(query: String, onChange: (String) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    val label = stringResource(R.string.search_city)
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherMark(Modifier.size(46.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onPrimaryContainer
            )
        }
        OutlinedTextField(
            value = query,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            placeholder = { Text(label) },
            leadingIcon = {
                Icon(painterResource(R.drawable.ic_search), null, tint = colors.primary)
            },
            trailingIcon = if (query.isEmpty()) null else {
                {
                    IconButton(onClick = { onChange("") }, modifier = Modifier.size(48.dp)) {
                        Icon(painterResource(R.drawable.ic_clear), stringResource(R.string.clear_search))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                unfocusedBorderColor = colors.outlineVariant,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                unfocusedPlaceholderColor = colors.onSurfaceVariant
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() })
        )
    }
}

@Composable
private fun SearchContent(
    status: SearchStatus,
    onRetry: () -> Unit,
    onSelect: (Location) -> Unit,
    modifier: Modifier
) {
    val focus = LocalFocusManager.current
    AnimatedContent(
        targetState = status,
        modifier = modifier,
        transitionSpec = {
            fadeIn(animationSpec = tween(durationMillis = 150)) togetherWith
                    fadeOut(animationSpec = tween(durationMillis = 0))
        },
        contentKey =  {it::class},
        label = "Search feedback"
    ) { current ->
        if (current is SearchStatus.Success) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(current.locations) { location ->
                    LocationCard(location) {
                        focus.clearFocus()
                        onSelect(location)
                    }
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                when (current) {
                    is SearchStatus.Error -> NetworkErrorCard(current.reason, onRetry)
                    SearchStatus.Loading -> {
                        CircularProgressIndicator()
                        Text(stringResource(R.string.search_loading), color = MaterialTheme.colorScheme.onBackground)
                    }
                    else -> EmptyState(noMatches = current == SearchStatus.NoMatches)
                }
            }
        }
    }
}

@Composable
private fun EmptyState(noMatches: Boolean) {
    val colors = MaterialTheme.colorScheme
    if (noMatches) {
        Icon(painterResource(R.drawable.ic_search), null, Modifier.size(48.dp), tint = colors.primary)
    } else {
        CityIllustration()
    }
    Text(
        stringResource(if (noMatches) R.string.no_matches_title else R.string.empty_title),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineSmall,
        color = colors.onBackground
    )
    Text(
        stringResource(if (noMatches) R.string.no_matches_hint else R.string.empty_hint),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge,
        color = colors.onSurfaceVariant
    )
}

@Composable
private fun LocationCard(location: Location, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_pin),
                contentDescription = null,
                modifier = Modifier.background(colors.primaryContainer, CircleShape).padding(11.dp),
                tint = colors.primary
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(location.name, style = MaterialTheme.typography.titleLarge)
                Text(location.country, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
            }
            Icon(
                painterResource(R.drawable.ic_back),
                contentDescription = null,
                modifier = Modifier.rotate(180f),
                tint = colors.primary
            )
        }
    }
}

@Preview
@Composable
private fun GuidePreview() {
    SkyViewTheme(dark = false) { SearchScreen(SearchUiState(), {}, {}, {}) }
}

@Preview(widthDp = 720, heightDp = 360)
@Composable
private fun ResultsPreview() {
    val locations = listOf(Location("Lima", "Perú"), Location("Lisboa", "Portugal"))
    SkyViewTheme(dark = true) {
        SearchScreen(SearchUiState("Li", SearchStatus.Success(locations)), {}, {}, {})
    }
}
