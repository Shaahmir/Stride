# Stride

A location-based travel planning Android application built with **Kotlin** and **Jetpack Compose**. Stride integrates Google Maps and device location services to provide location-aware functionality through a modern, multi-screen interface.

## About the App

Stride is an Android application focused on exploring and working with real-world locations. It combines Google Maps integration, device location access, and address lookup with a structured application architecture.

Originally started as a simple Shopping List application, the project has evolved into a location-based application with multiple screens, navigation, and ViewModel-based state management. It also provides flexible date and time range selection, along with comprehensive editing capabilities for managing entries.

## Features

* Google Maps integration for viewing and interacting with locations
* Access to the device's current location
* Location-based functionality
* Address lookup using geographic coordinates
* Time range selection for specifying start and end times
* Date range selection for specifying start and end dates
* Complete entry editing, including name, date, time, and location
* Navigation between multiple application screens
* ViewModel-based state management
* Modern multi-screen interface
* Light and dark theme support
* Built using Kotlin and Jetpack Compose

## Built With

* **Kotlin** – Primary programming language
* **Jetpack Compose** – Modern declarative UI toolkit
* **Android Studio** – Android development environment
* **ViewModel** – UI state and application logic management
* **Navigation** – Navigation between application screens
* **Google Maps** – Map integration and location visualization
* **Gradle** – Build automation

## App Architecture

Stride uses a structured Android application architecture rather than the original single-screen approach.

The application introduces:

* Multiple screens with dedicated responsibilities
* Navigation between application screens
* ViewModels for managing UI state and application logic
* Separation of UI components and application logic
* Android location services
* Google Maps integration

## API Configuration

Stride uses the Google Maps API, which requires an API key to enable map functionality.

For security reasons, API keys are not included in the repository. Developers must configure their own API key before running the project.

### Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/Shaahmir/Stride.git
   cd Stride
   ```

2. Create your local configuration file by copying the example:

   **Windows (PowerShell):**

   ```powershell
   Copy-Item local.properties.example local.properties
   ```

   **macOS / Linux:**

   ```bash
   cp local.properties.example local.properties
   ```

3. Open `local.properties` and add your Google Maps API key:

   ```properties
   sdk.dir=
   GOOGLE_MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY
   ```

4. Replace `YOUR_GOOGLE_MAPS_API_KEY` with your own Google Maps API key.

5. Configure the Android SDK path in `sdk.dir` if it is not already configured by Android Studio.

**Important:**
* Never commit your `local.properties` file or expose your API key publicly.
* `local.properties` is intended to remain local to your development environment.
* Make sure the required Google Maps APIs are enabled for your Google Cloud project.

## Download

Download the latest APK from the GitHub Releases page:

**[Download Latest APK](https://github.com/Shaahmir/Stride/releases/latest)**

## Running the Project

Clone the repository:

```bash
git clone https://github.com/Shaahmir/Stride.git
cd Stride
```

Follow the [API Configuration](#api-configuration) instructions before building the application.

Open the project in **Android Studio** and allow Gradle to sync.

The project can also be built from the command line.

### Windows

```powershell
.\gradlew.bat assembleDebug
```

### macOS / Linux

```bash
./gradlew assembleDebug
```

The generated debug APK will be available inside:

```text
app/build/outputs/apk/debug/
```

## Development Scope

The project covers the following Android development concepts and technologies:

* Kotlin for Android development
* Jetpack Compose UI development
* Compose state management
* ViewModel and UI state architecture
* Multi-screen application development
* Navigation between screens
* Google Maps integration
* Android location services
* Working with geographic coordinates and address lookup
* Date and time range selection
* Entry creation and comprehensive editing
* Light and dark themes
* Android project structure and Gradle
* API key and local configuration management
* Git and GitHub version control

The project continues to evolve with improvements to its functionality, user experience, and application architecture.

## Project History

Stride originally started as **Shopping List**, a simple single-screen application for managing shopping items.

With version 2.0.0, the project underwent a major transformation, introducing location-based functionality, Google Maps integration, navigation, and a more structured application architecture.

Version 2.1.0 further improves entry management with date and time range selection, expanded editing capabilities, and a refreshed application logo.

Previous releases remain available in the project's GitHub Releases history.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
