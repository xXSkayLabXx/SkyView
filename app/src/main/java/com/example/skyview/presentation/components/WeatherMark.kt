package com.example.skyview.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.skyview.R

@Composable
internal fun WeatherMark(modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.weather_mark), contentDescription = null, modifier = modifier)
}
