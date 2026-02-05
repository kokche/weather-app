package github.kokche.domain.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import github.kokche.domain.usecase.addNewCity.AddNewCityUseCase
import github.kokche.domain.usecase.addNewCity.AddNewCityUseCaseImpl
import github.kokche.domain.usecase.getcitiessuggestions.GetCitiesSuggestionUseCase
import github.kokche.domain.usecase.getcitiessuggestions.GetCitiesSuggestionUseCaseImpl
import github.kokche.domain.usecase.weeklyforecast.GetWeeklyWeatherForecastUseCase
import github.kokche.domain.usecase.weeklyforecast.GetWeeklyWeatherForecastUseCaseImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DomainModule {
    @Binds
    @Singleton
    fun bindsGetWeeklyWeatherForecastUseCase(getWeeklyWeatherForecastUseCaseImpl: GetWeeklyWeatherForecastUseCaseImpl): GetWeeklyWeatherForecastUseCase

    @Binds
    @Singleton
    fun bindsGetCitiesSuggestionUseCase(getCitiesSuggestionUseCase: GetCitiesSuggestionUseCaseImpl): GetCitiesSuggestionUseCase

    @Binds
    @Singleton
    fun bindsAddNewCityUseCase(addNewCityUseCase: AddNewCityUseCaseImpl): AddNewCityUseCase
}