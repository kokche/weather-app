package github.kokche.domain.usecase.getcitiessuggestions

import github.kokche.domain.repository.CityRepository
import javax.inject.Inject

internal class GetCitiesSuggestionUseCaseImpl @Inject constructor(
    private val repository: CityRepository,
) : GetCitiesSuggestionUseCase {
    override fun invoke(query: String): List<String> = if (query.isNotBlank()) {
        repository.getSuggestedCities(query)
    } else {
        emptyList()
    }
}