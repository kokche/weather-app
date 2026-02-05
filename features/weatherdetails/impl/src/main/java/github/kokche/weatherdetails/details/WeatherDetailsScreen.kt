package github.kokche.weatherdetails.details

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import github.kokche.uicomponents.components.AppTopBar
import github.kokche.uicomponents.components.TemperatureToggle
import github.kokche.uicomponents.components.forecast.ForecastItem
import github.kokche.uicomponents.components.forecast.ShortForecastItem
import github.kokche.uicomponents.utils.WeatherIconMapper
import kotlinx.coroutines.launch

@Composable
fun WeatherDetailsScreen(
    onBackClick: () -> Unit,
    viewModel: WeatherDetailsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lazyListSate = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onErrorHandled()
        }
    }
    WeatherDetailsContent(
        state = state,
        onBack = onBackClick,
        onDayClick = {
            scope.launch {
                lazyListSate.scrollToItem(0)
                viewModel.onDayClick(it)
            }
        },
        onToggleTemperature = viewModel::toggleTemperatureUnit,
        lazyListSate = lazyListSate
    )
}

@Composable
private fun WeatherDetailsContent(
    state: WeatherDetailsUiState,
    onBack: () -> Unit,
    onDayClick: (String) -> Unit,
    onToggleTemperature: () -> Unit,
    lazyListSate: LazyListState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        AppTopBar(
            username = state.city,
            showBackButton = false,
            onBackClick = onBack
        )
        when {
            state.isLoading -> {
                LoadingIndicator()
            }

            state.error != null -> {
                NoCityFoundView()
            }

            else -> {
                WeatherDetailsContainer(state, onToggleTemperature, onDayClick, lazyListSate = lazyListSate)
            }
        }
    }
}

@Composable
private fun WeatherDetailsContainer(
    state: WeatherDetailsUiState,
    onToggleTemperature: () -> Unit,
    onDayClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    lazyListSate: LazyListState,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        state = lazyListSate
    ) {

        item { WeatherDetailsHeader(state, onToggleTemperature) }

        item { WeatherDetailsCard(state) }

        item { Text(text = "Hourly Breakdown", style = MaterialTheme.typography.titleMedium) }

        item { WeatherHourlyForecast(state) }

        item {
            StatsGrid(
                humidity = state.humidity,
                wind = state.wind,
                pressure = state.pressure,
                visibility = state.visibility,
                cloudiness = state.cloudiness
            )
        }

        item { SunInfoDisplay(state) }

        item { Text(text = "5-Day Forecast", style = MaterialTheme.typography.titleMedium) }

        items(state.dailyForecast) { day ->
            ForecastItem(day, onClick = { onDayClick(day.id) }, modifier = Modifier)
        }
    }
}

@Composable
private fun SunInfoDisplay(state: WeatherDetailsUiState, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SunInfo(
                title = "Sunrise",
                time = state.sunrise,
                icon = Icons.Filled.WbSunny,
                tint = Color(0xFFFFC107) // Sunny yellow
            )
            SunInfo(
                title = "Sunset",
                time = state.sunset,
                icon = Icons.Filled.LightMode,
                tint = Color(0xFFFFC107) // Sunny yellow
            )
        }
    }
}

@Composable
private fun NoCityFoundView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "City not found",
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun LoadingIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun WeatherDetailsHeader(
    state: WeatherDetailsUiState,
    onToggleTemperature: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = state.title,
            style = MaterialTheme.typography.headlineMedium
        )
        TemperatureToggle(
            isFahrenheit = state.isFahrenheit,
            onToggle = onToggleTemperature
        )
    }
}

@Composable
private fun WeatherDetailsCard(state: WeatherDetailsUiState, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = WeatherIconMapper.getWeatherIcon(state.icon),
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = WeatherIconMapper.getIconColor(state.icon)
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = state.temperature,
                    style = MaterialTheme.typography.displayLarge
                )

                Text(
                    text = state.description,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeviceThermostat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Feels like ${state.feelsLike}")
                }
            }
        }
    }
}

@Composable
private fun WeatherHourlyForecast(state: WeatherDetailsUiState, modifier: Modifier = Modifier) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        items(state.hourlyData) { hour ->
            ShortForecastItem(hour)
        }
    }
}


@Composable
private fun StatsGrid(
    humidity: String,
    wind: String,
    pressure: String,
    visibility: String,
    cloudiness: String,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Humidity", humidity, Icons.Filled.WaterDrop, Modifier.weight(1f))
            StatCard("Wind", wind, Icons.Filled.Air, Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Pressure", pressure, Icons.Filled.Speed, Modifier.weight(1f))
            StatCard("Visibility", visibility, Icons.Filled.Visibility, Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard(
                "Cloudiness",
                cloudiness,
                Icons.Filled.Cloud,
                Modifier.weight(1f),
                iconTint = Color(0xFF81D4FA)
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    iconTint: Color = Color.Unspecified,

    ) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = iconTint
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun SunInfo(
    title: String,
    time: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Icon(icon, contentDescription = null, tint = tint)
        Spacer(Modifier.height(4.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
        Text(time, style = MaterialTheme.typography.titleMedium)
    }
}
