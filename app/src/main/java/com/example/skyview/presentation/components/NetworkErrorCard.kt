package com.example.skyview.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.skyview.R
import com.example.skyview.domain.NetworkError

@get:StringRes
private val NetworkError.message: Int
    get() = when (this) {
        NetworkError.Configuration -> R.string.error_configuration
        NetworkError.Connectivity -> R.string.error_connectivity
        NetworkError.Timeout -> R.string.error_timeout
        NetworkError.Decoding -> R.string.error_decoding
        NetworkError.Unexpected -> R.string.error_unexpected
        is NetworkError.Http -> when (status) {
            401, 403 -> R.string.error_access
            429 -> R.string.error_limit
            else -> R.string.error_http
        }
    }

@Composable
fun NetworkErrorCard(
    error: NetworkError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes title: Int = R.string.error_title
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WeatherMark(Modifier.size(80.dp))
            Text(
                stringResource(title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(stringResource(error.message), textAlign = TextAlign.Center)
            Button(onClick = onRetry, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}
