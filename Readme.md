# LiveTrack – Real-Time Location Tracking App

LiveTrack is an Android application that tracks a user's movement in real time, displays the travelled route on a map, and calculates the total distance covered.

The project focuses on practical Android development concepts such as location tracking, map integration, runtime permissions, GPS accuracy, and handling continuous location updates.

## Features

- **Current Location:** Fetch and display the user's current location.
- **Live Location Tracking:** Track location updates while a tracking session is active.
- **Live Route Visualization:** Display the travelled path on an interactive map.
- **Distance Calculation:** Calculate the total distance travelled using accepted location updates.
- **Location Filtering:** Filter inaccurate GPS readings and small coordinate variations to reduce unnecessary route points.
- **Permission Handling:** Handle foreground location permissions, including approximate and precise location access.
- **Location Settings:** Check device location settings and guide users to enable location services when required.


---

## Technology Stack

| Category                 | Technologies                                                        |
|--------------------------|---------------------------------------------------------------------|
| Language                 | Kotlin                                                              |
| UI Development           | Jetpack Compose, Material 3                                         |
| Architecture             | MVVM, Layered Architecture                                          |
| Dependency Injection     | Hilt                                                                |
| Location tracking        | Fused Location Provider                                             |
| Asynchronous Programming | Kotlin Coroutines                                                   |
| Navigation               | Navigation Compose                                                  |
| Build & Code Generation  | Gradle Kotlin DSL, KSP                                              |

---


### Project Structure

```text
com.example.livetrack/
│
├── app/
│   └── LiveTrackApp.kt
│
├── data/
│   └── repository/
│       └── LocationRepository.kt
│
├── di/
│   └── LocationModule.kt
│
├── presentation/
│   ├── components/
│   │   ├── CurrentLocationCard.kt
│   │   ├── LiveMap.kt
│   │   ├── LocationAction.kt
│   │   └── LocationSettingsHelper.kt
│   │
│   ├── navigation/
│   │   ├── AppNavigation.kt
│   │   └── ScreenRoute.kt
│   │
│   ├── screen/
│   │   ├── HomeScreen.kt
│   │   └── LiveTrackScreen.kt
│   │
│   └── viewmodel/
│       ├── LocationUiState.kt
│       └── LocationViewModel.kt
│
├── ui/theme/
│
└── MainActivity.kt
```

### Layer Responsibilities

- **Presentation Layer:** Contains Jetpack Compose screens, reusable UI components, navigation, and ViewModel classes. The ViewModel manages location state, tracking sessions, and distance calculations.
- **Data Layer:** Contains `LocationRepository`, which handles location retrieval and continuous location updates using Fused Location Provider.
- **Dependency Injection:** Uses Hilt to provide and manage application dependencies through `LocationModule`.
- **Application Layer:** Contains the application entry point and initializes the app-level configuration.



## Location Tracking Approach

LiveTrack uses the Fused Location Provider to receive location updates instead of continuously requesting GPS coordinates directly.

During a tracking session:

1. The app checks location permissions and device location settings.
2. The user starts a tracking session.
3. Location updates are collected using Kotlin Flow.
4. Inaccurate location readings are filtered.
5. A minimum distance threshold is applied to reduce GPS noise.
6. Accepted coordinates are added to the route.
7. The total distance is updated and displayed on the screen.

This filtering helps reduce unnecessary route points caused by GPS variations when the device is stationary.

## Getting Started

### Prerequisites

- Android Studio
- Android SDK
- Android device or emulator
- Google Play Services support for location functionality

### Installation

1. Clone the repository:

```bash
git clone https://github.com/deepak5204/LiveTrack-Android.git
```

2. Open the project in Android Studio.

3. Allow Gradle to sync the project.

4. Run the application on an Android device or emulator.

### Permissions

LiveTrack requires location permissions to provide its core functionality.

- `ACCESS_FINE_LOCATION` – For precise location access.
- `ACCESS_COARSE_LOCATION` – For approximate location access.
- `INTERNET` – For loading map resources.

Location access is requested at runtime, and the application checks device location settings before starting location-related operations.

## Challenges & Learnings

While building LiveTrack, I explored several practical Android development challenges:

- Working with continuous location updates using Kotlin Flow.
- Managing location permissions and device location settings separately.
- Understanding GPS accuracy and filtering noisy location readings.
- Calculating travelled distance from consecutive location coordinates.
- Rendering a route dynamically using MapLibre.
- Managing tracking state and location data through ViewModel.

The project helped me understand that reliable location tracking involves more than simply retrieving coordinates. Location accuracy, update frequency, permissions, and device behavior all affect the final experience.

## Future Improvements
- Background location tracking.
- Tracking session history.
- Saving and displaying previously travelled routes.
- Improving route accuracy and handling GPS outliers.


This project is part of my hands-on learning journey focused on Kotlin, Android development, and building practical mobile applications.