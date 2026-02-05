package github.kokche.domain.usecase.getcitiessuggestions

interface GetCitiesSuggestionUseCase {
    operator fun invoke(query: String): List<String>
}