package com.example.skyview.presentation.forecast

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import com.example.skyview.R

@Composable
internal fun ConditionIcon(
    url: String?,
    modifier: Modifier,
    imageLoader: ImageLoader = SingletonImageLoader.get(LocalContext.current)
) {
    val fallback = painterResource(R.drawable.weather_mark)
    AsyncImage(
        model = url,
        imageLoader = imageLoader,
        contentDescription = null,
        modifier = modifier,
        placeholder = fallback,
        fallback = fallback,
        error = fallback
    )
}
