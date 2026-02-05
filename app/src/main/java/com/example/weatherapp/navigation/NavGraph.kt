package com.example.weatherapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import github.kokche.city.city.CityListScreen
import github.kokche.home.home.HomeScreen
import github.kokche.navigation.Routes
import github.kokche.navigation.navType.InstantNavType
import github.kokche.weatherdetails.details.WeatherDetailsScreen

@Composable
internal fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: Routes = Routes.Home,
) {

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {

        composable<Routes.Home>() {
            HomeScreen(
                onWeatherClick = { city, date ->
                    val route = Routes.Details(date = date, city = city)
                    navController.navigate(route)
                }
            )
        }

        composable<Routes.Cities>() {
            CityListScreen(
                onCityClick = { city -> navController.navigate(Routes.Details(city)) },
                onBackClick = { navController.popBackStack() },
            )
        }

        composable<Routes.Details>(typeMap = mapOf(InstantNavType)) {
            WeatherDetailsScreen(
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}
