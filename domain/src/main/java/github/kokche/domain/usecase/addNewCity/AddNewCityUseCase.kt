package github.kokche.domain.usecase.addNewCity

import github.kokche.domain.repository.CityRepository
import javax.inject.Inject

interface AddNewCityUseCase {
    suspend operator fun invoke(cityName: String): Result<Unit>
}

