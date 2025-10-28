package com.jacobcrume.tupufoodwear.presentation

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import androidx.wear.tooling.preview.devices.WearDevices
import com.jacobcrume.tupufoodwear.presentation.theme.TupuFoodWearTheme
import com.jacobcrume.tupufoodwear.presentation.pages.HomeScreen
import com.jacobcrume.tupufoodwear.presentation.pages.QrPage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jacobcrume.tupufoodwear.presentation.composables.LoginScreen
import com.jacobcrume.tupufoodwear.presentation.pages.DishDetailScreen
import com.jacobcrume.tupufoodwear.presentation.pages.HomeViewModel
import com.jacobcrume.tupufoodwear.presentation.pages.HomeViewModelFactory
import com.jacobcrume.tupufoodwear.presentation.pages.onboarding.FinishedScreen
import com.jacobcrume.tupufoodwear.presentation.pages.onboarding.PhoneNumberScreen
import com.jacobcrume.tupufoodwear.presentation.pages.onboarding.VerificationScreen
import com.jacobcrume.tupufoodwear.presentation.pages.onboarding.WelcomeScreen

class SettingsViewModelFactory(private val repository: SettingsRepository) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        setTheme(android.R.style.Theme_DeviceDefault)

        // Create repository and ViewModel
        val settingsRepository = SettingsRepository(Settings.getInstance(applicationContext))
        val factory = SettingsViewModelFactory(settingsRepository)
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
            WearApp(settingsViewModel)
        }
    }
}

@Composable
fun WearApp(settingsViewModel: SettingsViewModel) {
    TupuFoodWearTheme {
        // Declare just one [AppScaffold] per app such as in the activity.
        // [AppScaffold] allows static screen elements (i.e. [TimeText]) to remain visible
        // during in-app transitions such as swipe-to-dismiss.
        AppScaffold {
            val navController = rememberSwipeDismissableNavController()
            // Observe state from ViewModel
            val cookie by settingsViewModel.cookie.collectAsState()
            val homeViewModel: HomeViewModel =
                viewModel(factory = HomeViewModelFactory(LocalContext.current))
            SwipeDismissableNavHost(
                navController = navController,
                startDestination = if (cookie == null) "onboarding/welcome" else "home"
            ) {
                Log.d("WearApp", "cookie: ${cookie.toString()}")
                composable("home") {
                    HomeScreen(
                        onQrClick = {
                            navController.navigate("qr_code")
                        },
                        onDishClick = { dishName ->
                            navController.navigate("meal/$dishName")
                        },
                        onLogoutClick = {
                            settingsViewModel.setCookie(null)
                            settingsViewModel.setQrCode(null)

                            navController.navigate("onboarding/welcome") {
                                popUpTo("home") { inclusive = true }
                            }
                        },
                        viewModel = homeViewModel,
                    )
                }
                composable("qr_code") {
                    QrPage()
                }

                composable("meal/{dishName}") {
                    val dishName = it.arguments?.getString("dishName") ?: "unknown"
                    val meals = homeViewModel.meals.collectAsState()
                    val meal = meals.value?.find { meal -> meal.dishes.any { dish -> dish.name == dishName } }
                    val dish = meal?.dishes?.find { dish -> dish.name == dishName }
                    if (meal != null && dish != null) {
                        DishDetailScreen(dish = dish, onEdgeButtonClicked = {
                            navController.popBackStack()
                        })
                    } else {
                        Log.d("WearApp", "Meal or dish not found: $dishName")
                        // You might want to show an error screen or a placeholder here
                    }
                }

                composable("onboarding/welcome") {
                    WelcomeScreen(onNextClick = {
                        navController.navigate("onboarding/phone_number")
                    })
                }

                composable("onboarding/phone_number") {
                    PhoneNumberScreen(
                        onNextClick = { phoneNumber ->
                            navController.navigate("onboarding/verification/$phoneNumber")
                        }
                    )
                }

                composable("onboarding/verification/{phoneNumber}") {
                    VerificationScreen(
                        onNextClick = {
                            navController.navigate("onboarding/finishedScreen")
                        },
                        phoneNumber = it.arguments?.getString("phoneNumber")!!
                    )
                }

                composable("onboarding/finishedScreen") {
                    FinishedScreen {
                        homeViewModel.fetchMenu()
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    // Preview does not have a ViewModel, so use a dummy one
    val dummyRepo = SettingsRepository(Settings.getInstance(LocalContext.current))
    val dummyViewModel = SettingsViewModel(dummyRepo)
    WearApp(dummyViewModel)
}