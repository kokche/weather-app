package github.kokche.city.city

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import github.kokche.domain.model.City
import github.kokche.domain.repository.CityRepository
import github.kokche.domain.usecase.addNewCity.AddNewCityUseCase
import github.kokche.domain.usecase.getcitiessuggestions.GetCitiesSuggestionUseCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CityViewModel @Inject constructor(
    private val cityRepository: CityRepository,
    private val getCitiesSuggestionUseCase: GetCitiesSuggestionUseCase,
    private val addNewCityUseCase: AddNewCityUseCase,
) : ViewModel() {

    //for now it is here but can be moved as a part of logic
    private val recommendedCities = persistentListOf("New York", "London", "Paris", "Sydney")
    private val isLoadingFlow = MutableStateFlow(false)
    private val errorFlow = MutableStateFlow<String?>(null)
    private val textFieldValuesFlow = MutableStateFlow(TextFieldValue())
    private val citiesFlow = cityRepository.getCities().map { it.toPersistentList() }
    private val suggestedCitiesFlow = textFieldValuesFlow.map { textFieldValue ->
        getCitiesSuggestionUseCase(textFieldValue.text).toPersistentList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), persistentListOf())

    val uiState: StateFlow<CityUiState> = combine(
        isLoadingFlow,
        citiesFlow,
        errorFlow,
        suggestedCitiesFlow,
        textFieldValuesFlow,
    ) { isLoading, cities, error, suggestedCities, textFieldValues ->
        CityUiState(
            cities = cities,
            isLoading = isLoading,
            error = error,
            suggestions = suggestedCities,
            newCity = textFieldValues,
            recommendedCities = recommendedCities
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), CityUiState())


    fun onCityNameChange(value: TextFieldValue) {
        textFieldValuesFlow.value = value
    }

    fun onAddCity(cityName: String) {
        viewModelScope.launch {
            isLoadingFlow.value = true
            addNewCityUseCase(cityName)
                .onFailure { errorFlow.value = "Error: ${it.message}" }
            isLoadingFlow.value = false
        }
    }

    fun onErrorHandled() {
        errorFlow.value = null
    }

    fun deleteCity(city: City) {
        viewModelScope.launch {
            cityRepository.deleteCity(city)
                .onFailure { errorFlow.value = "Error: ${it.message}" }
        }
    }
}
