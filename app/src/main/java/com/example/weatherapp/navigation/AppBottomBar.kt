package com.example.weatherapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import github.kokche.navigation.Routes
import kotlinx.serialization.ExperimentalSerializationApi

@OptIn(ExperimentalSerializationApi::class)
enum class BottomNavItem(
    val icon: ImageVector,
    val text: String = "",
    val route: String,
) {
    HOME(
        Icons.Default.Home,
        text = "Home",
        Routes.Home.serializer().descriptor.serialName
    ),
    CITIES(
        Icons.Default.LocationCity,
        text = "Cities",
        Routes.Cities.serializer().descriptor.serialName
    )
}

@Composable
fun AppBottomBar(
    navController: NavController,
) {
    val backStackEntry = navController.currentBackStackEntryAsState()
    NavigationBar {
        BottomNavItem.entries.forEach { item ->
            NavigationBarItem(
                selected = item.route.contains(backStackEntry.value?.destination?.route.orEmpty(), true),
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(item.route)
                    }
                },
                label = { Text(item.text) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.text
                    )
                },
            )
        }
    }
}
