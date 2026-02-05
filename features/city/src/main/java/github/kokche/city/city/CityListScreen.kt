package github.kokche.city.city

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import github.kokche.domain.model.City
import github.kokche.uicomponents.components.AppTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityListScreen(
    onBackClick: () -> Unit,
    onCityClick: (String) -> Unit,
    viewModel: CityViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onErrorHandled()
        }
    }

    CityListContent(
        onBackClick = onBackClick,
        state = state,
        onAddCity = viewModel::onAddCity,
        onDeleteCity = viewModel::deleteCity,
        onCityClick = onCityClick,
        onCityNameChange = viewModel::onCityNameChange,
    )
}

@Composable
private fun CityListContent(
    onBackClick: () -> Unit,
    state: CityUiState,
    onAddCity: (String) -> Unit,
    onDeleteCity: (City) -> Unit,
    onCityClick: (String) -> Unit,
    onCityNameChange: (TextFieldValue) -> Unit = {},
) {
    Column() {
        AppTopBar(
            username = "Search for Cities",
            showBackButton = true,
            onBackClick = onBackClick
        )
        CityContent(
            state = state,
            onAddCity = onAddCity,
            onDeleteCity = onDeleteCity,
            onCityNameChange = onCityNameChange,
            onCityClick = onCityClick
        )
    }
}

@Composable
private fun CityContent(
    state: CityUiState,
    onCityClick: (String) -> Unit,
    onAddCity: (String) -> Unit,
    onDeleteCity: (City) -> Unit,
    onCityNameChange: (TextFieldValue) -> Unit = {},
) {
    val listState = rememberLazyListState()
    Box() {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = state.newCity,
                onValueChange = onCityNameChange,
                label = { Text("Search city") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = state.error != null
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Show suggestions only when the user is typing
                when {
                    state.newCity.text.isBlank() -> {
                        newCityContent(
                            state,
                            onCityClick = onCityClick,
                            onAddCity = onAddCity,
                            onDeleteCity = onDeleteCity
                        )
                    }

                    state.suggestions.isNotEmpty() -> {
                        citySuggestionItems(state, onAddCity)
                    }
                }
            }
        }
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}

private fun LazyListScope.citySuggestionItems(
    state: CityUiState,
    onAddCity: (String) -> Unit,
) {
    items(state.suggestions, key = { it }) { suggestion ->
        Text(
            text = suggestion,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAddCity(suggestion) }
                .padding(vertical = 12.dp, horizontal = 16.dp)
        )
    }
}

private fun LazyListScope.newCityContent(
    state: CityUiState,
    onCityClick: (String) -> Unit,
    onAddCity: (String) -> Unit,
    onDeleteCity: (City) -> Unit,
) {
    item { SuggestionItemContent(state, onAddCity) }
    items(state.cities, key = { it.id }) { city ->
        CityItem(
            title = city.cityName,
            onClick = { onCityClick(city.cityName) },
            onDelete = { onDeleteCity(city) }
        )
    }
}

@Composable
private fun SuggestionItemContent(
    state: CityUiState,
    onAddCity: (String) -> Unit,
) {
    Column {
        Spacer(modifier = Modifier.height(8.dp))
        Text("Popular Cities", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        RecommendedCities(state, onAddCity)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Your Cities", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun RecommendedCities(state: CityUiState, onAddCity: (String) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(state.recommendedCities) { city ->
            Chip(city, onClick = { onAddCity(city) })
        }
    }
}

@Composable
private fun Chip(text: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun CityItem(
    title: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title)
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete"
                )
            }
        }
    }
}
