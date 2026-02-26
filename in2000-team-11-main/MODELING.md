USE CASE 1: View Gribfiles weather data
---

We have chosen to use a **sequence diagram** for this use case because it illustrates the interaction between the system that retrieves weather data from Gribfiles and how the information is presented to the user. Here we get to see the dynamic flow from request to response, which is essential to understand how the system behaves.

- Primary actor: User
- Secondary actor: System, ForecastScreen, ForecastViewModel, ForecastInformation, GribRepository, GribDataService, GribExtractor, GribXParser (collective term for the different parsers used for the weather data)
- Description: The use case describes how the system informs the user about weather data such as precipitation, wind, current and wave height based on the user’s location.
- Pre-conditions: User opens the app and the system has an internet connection to retrieve weather data from Gribfiles. The system also has access to the user's location.
- Post-conditions: The user is informed about weather data at their location.

Main flow:
1. User opens the app.
2. The system displays the ForecastScreen.
3. ForecastScreen asks ForecastViewModel to retrieve weather data (precipitation, wind, current, wave height).
4. ForecastViewModel instructs GribRepository to retrieve weather data for the user's location.
5. GribRepository specifies the area and type of weather data, and allows GribXParser to choose the appropriate method for data retrieval.
6. GribXParser selects the required parser and passes the arguments to GribExtractor.
7. GribExtractor asks GribDataService to retrieve the weather data file based on the area and type, and receives the file as a response.
8. GribExtractor sends the received weather data file to GribXParser for reading and parsing.
9. GribXParser reads the data from the file and returns a list of processed weather data points to GribRepository.
10. GribRepository sends the processed weather data to ForecastViewModel.
11. ForecastViewModel passes the processed weather data to ForecastInformation to be displayed.
12. ForecastInformation uses the processed data to format and displays it on ForecastScreen.
13. The user views the weather data on ForecastScreen.

Alternative flow: -

The sequence diagram:
```mermaid
sequenceDiagram
    actor User
    participant System
    participant ForecastScreen
    participant ForecastViewModel
    participant ForecastInformation
    participant GribRepository
    participant GribDataService
    participant GribExtractor
    participant GribXParser

    User ->> System: opens the app
    System ->> ForecastScreen: displays ForecastScreen
    ForecastScreen ->> ForecastViewModel: fetch weather data
    ForecastViewModel ->> GribRepository: request weatherdata (position: userposition)
    GribRepository ->> GribXParser: submits area and datatype, select appropriate parser
    GribXParser -->> GribExtractor: forwards arguments for area and datatype
    GribExtractor ->> GribDataService: retrieves file based on area and type (Grib API)
    GribDataService ->> GribExtractor : returns file from API
    GribExtractor ->> GribXParser: returns readable data
    GribXParser -->> GribRepository: returns list of weather data points
    GribRepository -->> ForecastViewModel: sends processed weather data points
    ForecastViewModel ->> ForecastInformation: provides processed weather data points for display
    ForecastInformation ->> ForecastScreen: displays updated weather data
    ForecastScreen ->> System: informs about displaying weather data
    System ->> User: presents weather data
```


USE CASE 2: See MetAlerts hazard alerts
---

We have chosen to utilize the **use case diagram** because it gives us a good overview of how the user interacts with the system to receive important information about potential hazards in their area. It defines clear system boundaries, as well as illustrates how the MetAlerts API is used.

- Primary actor: User
- Secondary actor: MetAlerts API
- Description: The use case describes how a user receives and is informed about hazard alerts based on their location. In the case of active hazard alerts, the user will be informed about this, and they can read the summary alert or get more info. If there are no hazard alerts at the user's location, the user will also be informed about this.
- Pre-conditions: The user opens the app and the system has an internet connection to retrieve hazard alerts from MetAlerts. The system also has access to the user's location.
- Post-conditions: The user is informed whether there are hazard alerts or not at their location.

Main flow:
1. User opens the app.
2. The system retrieves all hazard alerts from the MetAlerts API.
3. The system displays hazard alerts at the user's location.
4. The system indicates the hazard by lighting up the alert icon.
5. The user taps the alert icon.
6. The system displays information about the hazard for the user's location.

Alternative flow:<br>
2.1 The system determines that there are no active hazard alerts.<br>
2.2 The user taps the alert icon.<br>
2.3 The system displays a message informing the user that there are no hazard alerts at the user's location.<br>

3.1 The user searches for and selects a new location.<br>
3.2 The system retrieves hazard alerts for the selected location.<br>
3.2 The system displays hazard alerts for the selected location.<br>
3.3. Continues from step 4 in the main flow.

The use case diagram:
![Use case diagram](graphs/use_case_diagram.jpg)


---

USE CASE 3: Threshold for weather preference
---

The usage of an **activity diagram** gives us an overall control flow and describes how possible outcomes of an activity can affect the flow. It shows us which decision points exist, and clearly communicates the process so that it is easier to understand how the system works.

- Primary actor: User
- Secondary actor: -
- Description: The use case describes how a user can set up their own preferences for weather conditions (wind, precipitation, wave height and current) which are then reflected as a message on the ForecastScreen. Here, the user will be informed on whether the weather conditions are good or bad in relation to the threshold they set.
- Pre-conditions: The user opens the app and the system has an internet connection to retrieve hazard alerts. The system also has access to the user's location to retrieve local weather data.
- Post-conditions: The system informs the user whether the weather conditions (good, bad or be careful) are in line with their preferences and the current weather data.

Main flow:
1. User opens the app.
2. Through the “Preferences” icon in the bottom menu, the user navigates to a new screen where they can set their preferences for the weather.
3. The given preferences are compared with the actual weather conditions.
4. The system then informs the user about the weather conditions based on their given preferences.

Alternative flow: -

The activity diagram:
![Activity diagram](graphs/activity_diagram.jpg)

---

USE CASE 4: View boat traffic
---

The use of a **class diagram** for this use case helps us visualize the classes that handle retrieving, storing, and displaying boat traffic. It illustrates how the system structures boat traffic data.

- Primary actor: User
- Secondary actor: BarentsWatch API, BoatScreen, BoatViewModel, MapViewModel, BarentsWatchAuthService, AisPosition, AisDataService, AisRepository
- Description: The use case describes how a user can get an overview of live boat traffic in the vicinity. This is helpful when the user wants to map their own route and wants to know where the boats are so that they can avoid the boat traffic.
- Pre-conditions: The system has access to the user's location, and has internet access to retrieve the BarentsWatch API. The BarentsWatch API is also available and responds to requests.
- Post-conditions: The user gets a visual representation of the boat traffic on the map.

Main flow: -

Alternative flow: -

The class diagram:
```mermaid
classDiagram
    class MapScreen {
        <<Composable Function>>
        -mapViewModel: MapViewModel
        -metalertsViewModel: MetalertsViewModel
        -showLayerSelector: Boolean = false
        -initialLayer: GribWeatherType
        -showBoats: Boolean = false
    }

    class BoatScreen {
        <<Composable Function>>
        -metAlertsViewModel: MetalertsViewModel
        -boatViewModel: BoatViewModel
        -topAppBarViewModel: TopAppBarViewModel
        -mapViewModel: MapViewModel
        -navController: NavController
        -connectivityObserver: ConnectivityObserver

        -showPopup: MutableState
        -connectionState: State
        -isNoInternetDialogVisible: MutableState
    }

    class BoatViewModel {
        -repository: AisRepository
        +error: StateFlow~String?~
        +refreshAisData()
    }

    class MapViewModel {
        +gribRepository: GribRepository
        +locationRepository: LocationRepository
        +aisRepository: AisRepository

        -boatPositions: StateFlow~List~AisPosition~~
        -isLoadingBoats: StateFlow~Boolean~
    }

    class BarentsWatchAuthService {
        +getAccessToken() String?
    }
    
    class AisPosition {
        <<data class>>
        +mmsi: Int?
        +name: String?
        +latitude: Double?
        +longitude: Double?
        +courseOverGround: Double?
        +speedOverGround: Double?
        +trueHeading: Int?
        +rateOfTurn: Int?
        +shipType: Int?
        +msgtime: String?
    }

    class AisDataService {
        +aisPositions: StateFlow~List~AisPosition~~
        +isLoading: StateFlow~Boolean~
        +error: StateFlow~String?~
        +startContinuousFetching(authToken: String, fetchInterval: Long)
        +stopContinuousFetching()
        +fetchLatestAisData(authToken: String)
    }

    class AisRepository {
        <<Singleton>>
        -authService: BarentsWatchAuthService
        -dataService: AisDataService
        +aisPositions: StateFlow~List~AisPosition~~
        +aisData: StateFlow~List~AisData~~
        +isLoading: StateFlow~Boolean~
        +error: StateFlow~String?~
        +startContinuousFetching(viewModelScope: ViewModel, fetchInterval: Long)
        +stopAisDataFetching()
        +refreshAisData()
        +getInstance(): AisRepository
    }

    AisRepository ..> BarentsWatchAuthService : authenticates
    AisRepository ..> AisDataService : uses
    AisRepository o-- AisPosition : exposes
   
    AisDataService --> AisPosition : uses

    BoatScreen *-- BoatViewModel : uses
    BoatScreen --> MapScreen : uses

    BoatViewModel ..> AisRepository : accesses

    MapScreen *-- MapViewModel : uses

    MapViewModel --> AisRepository : uses
```
