package com.example.skyview

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.example.skyview.presentation.forecast.ConditionIcon
import java.io.ByteArrayOutputStream
import java.util.concurrent.CopyOnWriteArrayList
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ConditionIconTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun rendersAnHttpsImageAndUsesTheSameFallbackForFailedAndMissingImages() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val requests = CopyOnWriteArrayList<String>()
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.MAGENTA)
        val bytes = ByteArrayOutputStream().apply {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, this)
        }.toByteArray()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            requests.add(request.url.toString())
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(if (request.url.encodedPath == "/sun.png") 200 else 404)
                .message("Fixture")
                .body(bytes.toResponseBody("image/png".toMediaType()))
                .build()
        }.build()
        val loader = ImageLoader.Builder(context)
            .diskCache(null)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { client })) }
            .build()
        val sun = "https://cdn.weatherapi.com/sun.png"
        val failed = "https://cdn.weatherapi.com/missing.png"
        try {
            compose.setContent {
                Row {
                    ConditionIcon(sun, Modifier.size(64.dp).testTag("sun"), loader)
                    ConditionIcon(failed, Modifier.size(64.dp).testTag("failed"), loader)
                    ConditionIcon(null, Modifier.size(64.dp).testTag("missing"), loader)
                }
            }
            fun center(tag: String) = compose.onNodeWithTag(tag).captureToImage().let {
                it.toPixelMap()[it.width / 2, it.height / 2]
            }
            compose.waitUntil(10_000) {
                requests.size >= 2 && center("sun").let { it.red > 0.95f && it.blue > 0.95f && it.green < 0.05f }
            }
            assertEquals(listOf(failed, sun), requests.sorted())
            assertEquals(center("missing"), center("failed"))
        } finally {
            loader.shutdown()
        }
    }
}
