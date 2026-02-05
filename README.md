# Weather App

A modern Android weather application built with Kotlin and Jetpack Compose, following Clean Architecture principles. The app provides real-time weather information, forecasts, and city management features.

## Features

- 🌤️ **Current Weather Display** - View current weather conditions for your location or any city
- 📍 **Location-Based Weather** - Automatically fetch weather based on your device's location
- 🌡️ **Temperature Unit Toggle** - Switch between Celsius and Fahrenheit
- 📅 **5-Day Weather Forecast** - View detailed weather forecasts for the upcoming days
- 🏙️ **City Management** - Add and manage multiple cities to track weather
- 🎨 **Modern UI** - Beautiful Material Design 3 interface with smooth animations
- 💾 **Offline Support** - Cached weather data using Room database

## Architecture

The project follows **Clean Architecture** principles with a modular structure:

```
Weather Application/
├── app/                    # Main application module
├── data/                   # Data layer (API, Database, Repositories)
├── domain/                 # Domain layer (Use cases, Models, Interfaces)
├── features/               # Feature modules
│   ├── home/              # Home screen feature
│   ├── weatherdetails/    # Weather details feature
│   └── city/              # City management feature
├── navigation/            # Navigation module
├── uicomponents/          # Shared UI components
└── commonutils/           # Common utilities
```

### Architecture Layers

- **Presentation Layer**: Jetpack Compose UI with ViewModels
- **Domain Layer**: Business logic, use cases, and domain models
- **Data Layer**: Repository implementations, API services, and local database

## Tech Stack

### Core Technologies
- **Kotlin** - Programming language
- **Jetpack Compose** - Modern UI toolkit
- **Material Design 3** - UI components and theming

### Libraries & Frameworks
- **Hilt** - Dependency injection
- **Retrofit** - REST API client
- **OkHttp** - HTTP client with logging
- **Room** - Local database
- **Kotlin Coroutines** - Asynchronous programming
- **Kotlin Serialization** - JSON serialization
- **Navigation Compose** - Navigation between screens
- **Accompanist Permissions** - Runtime permissions handling
- **Google Play Services Location** - Location services

## Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 11 or higher
- Android SDK 26 (Android 8.0) or higher
- OpenWeather API key

## Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd "Weather Application"
   ```

2. **Get OpenWeather API Key**
   - Sign up at [OpenWeatherMap](https://openweathermap.org/api)
   - Get your free API key

3. **Configure API Key**
   - Go to `data/build.gradle.kts` file in `data` module
   - Exchange to your API key:
     ```properties
     OPENWEATHER_API_KEY=your_api_key_here
     ```
   - The API key is automatically injected via `ApiKeyInterceptor`

4. **Build and Run**
   - Open the project in Android Studio
   - Sync Gradle files
   - Run the app on an emulator or physical device

## Project Structure

### Modules

- **app**: Main application entry point, navigation setup
- **data**: 
  - Remote API service (OpenWeather API)
  - Local database (Room)
  - Repository implementations
  - Data mappers
- **domain**: 
  - Use cases (GetWeather, AddCity, etc.)
  - Domain models
  - Repository interfaces
- **features/home**: Home screen with current weather and forecast
- **features/weatherdetails**: Detailed weather information screen
- **features/city**: City search and management
- **navigation**: Navigation graph and routes
- **uicomponents**: Reusable UI components (cards, toggles, etc.)
- **commonutils**: Utility functions and extensions

## API Integration

The app uses the [OpenWeatherMap API](https://openweathermap.org/api) to fetch weather data:

- **Current Weather API** - Get current weather conditions
- **5-Day Forecast API** - Get weather forecast for 5 days

API endpoints are configured in `OpenWeatherApiService` and the base URL is set in the `NetworkModule`.

## Permissions

The app requires the following permissions:

- `INTERNET` - Fetch weather data from API
- `ACCESS_FINE_LOCATION` - Get precise location for weather
- `ACCESS_COARSE_LOCATION` - Get approximate location for weather

Location permissions are requested at runtime using Accompanist Permissions library.

## Building the Project

### Build Variants
- **Debug**: Development build with debug symbols
- **Release**: Production build (requires signing configuration) and further configuration

### Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

## Acknowledgments

- [OpenWeatherMap](https://openweathermap.org/) for providing weather data API
- Android Jetpack team for excellent libraries
- Material Design team for design guidelines
