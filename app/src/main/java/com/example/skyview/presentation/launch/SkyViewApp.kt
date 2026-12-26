package com.example.skyview.presentation.launch

import android.animation.ValueAnimator
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.skyview.presentation.forecast.ForecastDetail
import com.example.skyview.presentation.forecast.ForecastScreen
import com.example.skyview.presentation.forecast.ForecastViewModel
import com.example.skyview.presentation.search.SearchScreen
import com.example.skyview.presentation.search.SearchViewModel
import kotlinx.serialization.Serializable

@Serializable
private object Splash

@Serializable
private object Main

@Composable
fun SkyViewApp(viewModel: LaunchViewModel) {
    val controller = rememberNavController()
    val motion = ValueAnimator.areAnimatorsEnabled()
    NavHost(
        navController = controller,
        startDestination = Splash,
        enterTransition = { if (motion) fadeIn(tween(260)) else EnterTransition.None },
        exitTransition = { if (motion) fadeOut(tween(220)) else ExitTransition.None }
    ) {
        composable<Splash> {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(motion) {
                if (!motion) viewModel.onFrame(0, false)
                while (!viewModel.uiState.value.complete) {
                    withFrameMillis { viewModel.onFrame(it, true) }
                }
                controller.navigate(Main) {
                    popUpTo<Splash> { inclusive = true }
                    launchSingleTop = true
                }
            }
            if (motion) LaunchScreen(progress = state.progress)
        }
        composable<Main> { entry ->
            val search = hiltViewModel<SearchViewModel>()
            val state by search.uiState.collectAsStateWithLifecycle()
            SearchScreen(state, search::onQueryChange, search::retry) { location ->
                if (controller.currentBackStackEntry == entry) {
                    controller.navigate(ForecastDetail(location.name, location.country, location.id))
                }
            }
        }
        composable<ForecastDetail> { entry ->
            val forecast = hiltViewModel<ForecastViewModel>()
            val state by forecast.uiState.collectAsStateWithLifecycle()
            ForecastScreen(
                state = state,
                onBack = { if (controller.currentBackStackEntry == entry) controller.popBackStack() },
                onRetry = forecast::retry
            )
        }
    }
}
