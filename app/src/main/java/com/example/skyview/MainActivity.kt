package com.example.skyview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.skyview.presentation.launch.LaunchViewModel
import com.example.skyview.presentation.launch.SkyViewApp
import com.example.skyview.presentation.theme.SkyViewTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val launchViewModel by viewModels<LaunchViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkyViewTheme { SkyViewApp(launchViewModel) }
        }
    }
}
