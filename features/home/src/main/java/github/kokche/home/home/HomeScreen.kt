package github.kokche.home.home

import android.Manifest
import android.annotation.SuppressLint
import android.location.Location
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import github.kokche.uicomponents.components.PermissionBox
import github.kokche.uicomponents.components.TemperatureToggle
import github.kokche.uicomponents.components.forecast.ForecastItem
import github.kokche.uicomponents.utils.WeatherIconMapper
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.time.Instant

@SuppressLint("MissingPermission")
@Composable
fun HomeScreen(
    onWeatherClick: (String, Instant?) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lazyListSate = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val locationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val permissions = listOf(
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION,
    )
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onErrorHandled()
        }
    }
    PermissionBox(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        permissions = permissions,
        requiredPermissions = listOf(permissions.first()),
        onGranted = {
            LaunchedEffect(Unit) {
                updateUserLocation(
                    it,
                    locationClient,
                    { location ->
                        viewModel.updateLocation(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                    })
            }
            HomeContent(
                state = state,
                onWeatherClick = {
                    scope.launch {
                        viewModel.onWeatherClick(it)
                        lazyListSate.scrollToItem(0)
                    }
                },
                onToggle = viewModel::onToggleTemperatureUnitClick,
                lazyListState = lazyListSate
            )
        },
    )


    LaunchedEffect(state.navEvent) {
        when (val event = state.navEvent) {
            is HomeNavEvent.NavigateToDetails -> {
                onWeatherClick(event.city, event.time)
            }

            else -> Unit
        }
        viewModel.onEventConsumed()
    }
}

@RequiresPermission(anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
private suspend fun updateUserLocation(
    grantedPermissions: List<String>,
    locationClient: FusedLocationProviderClient,
    updateLocation: (Location) -> Unit,
) {
    val priority = if (grantedPermissions.contains(Manifest.permission.ACCESS_FINE_LOCATION)) {
        Priority.PRIORITY_HIGH_ACCURACY
    } else {
        Priority.PRIORITY_BALANCED_POWER_ACCURACY
    }

    (locationClient.lastLocation.await() ?: locationClient.getCurrentLocation(priority, CancellationTokenSource().token)
        .await())?.let {
        updateLocation(it)
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onWeatherClick: (String?) -> Unit,
    onToggle: () -> Unit,
    lazyListState: LazyListState,
) {
    if (state.isLoading) {
        LoadingIndicator()
    } else {
        WeatherOverview(
            state = state,
            onWeatherClick = onWeatherClick,
            onToggle = onToggle,
            lazyListState = lazyListState
        )
    }
}

@Composable
private fun WeatherOverview(
    state: HomeUiState,
    onWeatherClick: (String?) -> Unit,
    onToggle: () -> Unit,
    lazyListState: LazyListState = rememberLazyListState(),
) {
    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {

        item {
            WeatherHeader(state, onToggle)
        }

        item {
            WeatherCard(onWeatherClick, state)
        }

        item {
            Text(
                text = "5-Day Forecast",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(state.forecast, key = { it.id }) { day ->
            ForecastItem(
                day = day,
                onClick = { onWeatherClick(day.id) }
            )
        }
    }
}

@Composable
private fun WeatherHeader(
    state: HomeUiState,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = state.title,
            style = MaterialTheme.typography.headlineMedium
        )
        TemperatureToggle(
            isFahrenheit = state.isFahrenheit,
            onToggle = onToggle
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = "Location",
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = state.city,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
private fun WeatherCard(
    onWeatherClick: (String?) -> Unit,
    state: HomeUiState,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onWeatherClick(null) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = WeatherIconMapper.getWeatherIcon(state.icon),
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = WeatherIconMapper.getIconColor(state.icon)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = state.temperature,
                style = MaterialTheme.typography.displayLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.description,
                style = MaterialTheme.typography.titleMedium
            )
        }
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
