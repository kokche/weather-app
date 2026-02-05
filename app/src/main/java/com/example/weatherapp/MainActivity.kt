package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.navigation.AppBottomBar
import com.example.weatherapp.navigation.AppNavGraph
import dagger.hilt.android.AndroidEntryPoint
import github.kokche.uicomponents.theme.WeatherAppTheme
import github.kokche.uicomponents.utils.LocalInnerPadding

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherAppTheme(dynamicColor = false) {
                val navController = rememberNavController()
                Scaffold(
                    bottomBar = { AppBottomBar(navController = navController) }
                ) { padding ->
                    CompositionLocalProvider(LocalInnerPadding provides padding) {
                        AppNavGraph(
                            navController = navController,
                            modifier = Modifier.padding(bottom = padding.calculateBottomPadding())
                        )
                    }
                }
            }
        }
    }
}