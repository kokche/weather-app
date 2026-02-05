package github.kokche.city.city

import androidx.compose.ui.text.input.TextFieldValue
import github.kokche.domain.model.City
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class CityUiState(
    val cities: ImmutableList<City> = persistentListOf(),
    val newCity: TextFieldValue = TextFieldValue(),
    val recommendedCities: ImmutableList<String> = persistentListOf(),
    val suggestions: ImmutableList<String> = persistentListOf(), // For search suggestions
    val isLoading: Boolean = false,
    val error: String? = null
)
