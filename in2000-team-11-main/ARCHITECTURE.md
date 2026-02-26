# Technologies
The app targets API level 34, as it provides access to modern Android features such as improved permissions handling and background task management. IN2000 V25 requires API level 34 or above, but our app is compatible with API levels 24 to 34.

The app uses Android Gradle Plugin version 14, as it was the most stable release at the start of the course. The app is compatible with Android Gradle Plugin version 7 to 14.  

## APIs
Most APIs return data in JSON or NetCDF format. GRIB data is converted using internal tools to enable parsing into usable Kotlin data classes.

- Gribfiles: Weather-data for the coast of Oslo and Western Norway.
- AIS: Boat-data for the coast of Norway.
- MetAlerts: Weather Alerts for dangerous weather conditions throughout Norway.
- OceanForecast: Weather Forecast for the ocean areas. (We only use the temperature-data)
- Kartverket: Lists of place-names in Norway, connected to lists of corresponding coordinates.
- LocationForecast: Weather forecast for a specified area

# The Architecture

The app implements the Model-View-ViewModel-architecture (MVVM), as it is the recommended architecture for android development to maintain the singular source of truth. This also allowed different team members to work independently on UI, data logic, and API integration without merge conflicts or tight coupling.
Each layer can only call upon functions from the layer below them.
- View / UI  : Presentation of the data. Very basic in its optimal form, redirecting the necessary work to the corresponding ViewModel.
- ViewModel  : Each screen, and component that takes input, has its own ViewModel. Presents the data to the View-layer, handles changes in variables based on the users input.
- Repository : Processes the data from the DataSource. Functions sorts data from the DataSource, refines it for each relevant situation.
- DataSource : Drawing raw data from the DataSource. APIs are connected to the app through their own DataSource.

In the MainActivity, three things are created: LocationRepository, ConnectivityObserver, and the Navigation. 
The first requests the users location to be used for focusing API-calls and retrieving the most relevant data. LocationRepository is a Singleton-class. If the Location Permission is denied, the location defaults to Oslofjorden. 
The second halts the app if the user isn't connected to the internet.
Navigation is the metaphorical seed which the app grows from. The component handles the navigation between the different screens, as well as sending the same ViewModels to each screen:
- MapViewModel is shared by the WeatherScreen and the BoatScreen, as it handles shared variables such as zoom-level, camera-position, and user-location. Both screen display the same map with different layers of data. 
- TopAppBarViewModel is shared amongst the three data-displaying screens, as it handles searching for data about specific locations
- MetAlertsViewModel is shared amongst the three data-displaying screens, as our course requires us to display each weather-alert on the map based on its coordinates. We also implemented a pop-up in the forecast screen. 

Beyond these shared ViewModels are each viewmodel initiated by their respective screen. In turn, the ViewModels initiate or take in data from repositories. There the DataSources are initiated to retrieve settings and make API-calls. This pyramid of initialization maintains the Singular Source of Truth to the best of our abilities.

## About each screen

**ForecastScreen**: Acts as the home screen and aggregates most of the app's data. It also initiates many of the first API calls.\
**WeatherScreen**: Displays weather data via MapBox. Shares camera-state and user-location with BoatScreen.\
**BoatScreen**: Focused on AIS-data. Auto-updates every 6000ms.\
**SettingScreen**: Handles long-term user preferences via Proto Datastore. Could be renamed to “PreferenceScreen” for clarity. 

# Organising of the Code
Each API has a folder containing its datasource, repository, and relevant data-classes. 
Each Screen or data-reliant component has a folder containing its Compose-functions and ViewModel.

```
/appName        // Basics for starting the app. Called upon from the main method.
/data           // DataSources, Repositories, and data classes and API-components.
  └── ais/              // AIS: collects current positions of major boat-trafficants 
  └── auth/             // authenthication keys for e.g. the AIS-data
  └── grib/             // data-classes for each data-type from the Gribfiles-API
  └── gribData/         // Gribfiles-API : Extracting, Parsing, Filtering, Presenting
  └── location/         // requests the devices location. 
  └── metalerts/        // MetAlerts: collects the current weather alerts 
  └── network/          // Connection-Observation
  └── oceanforecast/    // OceanForecast: collects current water temperature
  └── searchapi/        // Kartverket: place-suggestions & coordinates by input
  └── setting/          // saves the users preferences for long-term-storage.
  └── weatherapi        // Location-based forecast: Wind, Weather, & Precipitation 
/ui
  └── boat/             // BoatScreen: MapScreen + AIS-data
  └── components/       // Universal components used in several Composables.
  └── forecast/         // ForecastScreen: Evaluates the weather based on the users preferences
  └── map/              // MapScreen : Base layer to display data over.
  └── metalerts/        // Popup on ForecastScreen: Displays MetAlerts-data when relevant. 
  └── setting/          // SettingScreen : Registers preferences for weather conditions
  └── theme/            // Design System : Colors, Fonts
  └── topappbar/        // TopAppBar : Kartverket + Location management on each screen. 
  └── weather/          // WeatherScreen : GribFiles-{ WIND | PRECIPITATION | CURRENT | WAVES }
```

# Feature Implementation Example

**ForecastScreen Evaluation Feature**:
- UI: ForecastScreen.kt 
- ViewModel: ForecastViewModel.kt 
- Repository: WeatherApiRepository.kt 
- DataSources: WeatherApiDataSource.kt

**Flow**:
BoatScreen -> BoatViewModel -> AisRepository -> DataSources -> APIs

# Error handling & Robustness

All API-calls use try-catch blocks. 
State is preserved across rotation using lifecycle-aware ViewModels and Compose's rememberSaveable. The app will therefore scale to fit the users device, and upon rotation the app should maintain functionality.
Fallback UI or error messages are shown when APIs fail.
When the user is without connection, the app will display an error and halt API-calls until connection is restored.

In the event of API failure, we show error messages and avoid crashing. In some cases (e.g., no location), we fall back to default data (e.g. default location is Oslofjorden).

# Testing

We have implemented a total of 12 tests:
- 3 testing the repositories
- 8 testing the data parsing

Due to time constraints, we prioritized testing of business logic and data parsing. UI tests were not implemented but could be added via Jetpack Compose testing utilities.

# Extending the App

**Guidelines for New Features**:
- Create a DataSource for new API access.
- Add a Repository for business logic and data transformation.
- Build a ViewModel to expose that data to the UI.
- Create UI in a relevant /ui/<feature>/ folder.
- Write tests for both parsing and repository logic.

**Best Practices**:
- Keep each class in its own file.
- Create Singletons where appropriate, such as Repositories and DataSources.
- Minimize logic in the UI.
- Stick to MVVM structure.
- Create tests alongside creating new classes and functions
- Document new third-party icons or assets.
