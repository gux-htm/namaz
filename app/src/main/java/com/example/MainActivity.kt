package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.DailyDetailsScreen
import com.example.ui.screens.MonthlyTimingsScreen
import com.example.ui.theme.SalahTimesTheme
import com.example.viewmodel.PrayerScheduleViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // White icons over the deep emerald masthead; dark gesture pill over warm ivory bottom
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            SalahTimesTheme {
                SalahTimesApp()
            }
        }
    }
}

private object SalahRoutes {
    const val MONTHLY = "monthly"
    const val DAILY_ARG_DAY = "dayNumber"
    const val DAILY_PATTERN = "daily/{$DAILY_ARG_DAY}"

    fun daily(dayNumber: String): String = "daily/$dayNumber"
}

@Composable
fun SalahTimesApp(
    viewModel: PrayerScheduleViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val monthlyListState = rememberLazyListState()

    NavHost(
        navController = navController,
        startDestination = SalahRoutes.MONTHLY,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> (fullWidth * 0.22f).toInt() },
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
            ) + fadeIn(animationSpec = tween(durationMillis = 240))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -(fullWidth * 0.10f).toInt() },
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            ) + fadeOut(animationSpec = tween(durationMillis = 200))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -(fullWidth * 0.10f).toInt() },
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            ) + fadeIn(animationSpec = tween(durationMillis = 220))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> (fullWidth * 0.22f).toInt() },
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            ) + fadeOut(animationSpec = tween(durationMillis = 200))
        },
    ) {
        composable(route = SalahRoutes.MONTHLY) {
            MonthlyTimingsScreen(
                uiState = uiState,
                listState = monthlyListState,
                onDaySelected = { selectedDay ->
                    navController.navigate(SalahRoutes.daily(selectedDay.dayNumber)) {
                        launchSingleTop = true
                    }
                },
                onRetry = viewModel::loadSchedule,
            )
        }

        composable(
            route = SalahRoutes.DAILY_PATTERN,
            arguments = listOf(
                navArgument(SalahRoutes.DAILY_ARG_DAY) { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val dayNumber = backStackEntry.arguments?.getString(SalahRoutes.DAILY_ARG_DAY).orEmpty()
            val selectedDay = viewModel.findDay(dayNumber)

            DailyDetailsScreen(
                day = selectedDay,
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}
