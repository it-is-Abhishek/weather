# WeatherSnap

WeatherSnap is a Jetpack Compose Android app for searching city weather, capturing a photo, saving a weather report, and recovering unfinished report drafts after rotation or process death.

## Setup

1. Open this folder in Android Studio.
2. Let Gradle sync the project.
3. Run the `app` configuration on a device or emulator with a camera.

The app uses free Open-Meteo APIs and does not require an API key.

## Architecture

Package: `com.weathersnap`

- `di`: Hilt modules for Retrofit, Room, repositories, and dispatchers.
- `data.remote`: Open-Meteo Retrofit API, DTOs, mappers, and `WeatherRepositoryImpl`.
- `data.local`: Room entities, DAO, database, DataStore draft preferences, and `ReportRepositoryImpl`.
- `domain`: app models, repository contracts, and use cases.
- `ui`: Compose navigation, screens, reusable components, and theme.
- `utils`: image compression, file management, and weather code mapping.

The UI talks to ViewModels only. ViewModels use domain repositories/use cases. Repositories own networking, persistence, draft cleanup, and file movement.

## APIs

Geocoding:

`https://geocoding-api.open-meteo.com/v1/search`

Weather:

`https://api.open-meteo.com/v1/forecast`

The weather request uses current values for temperature, relative humidity, pressure, weather code, and wind speed.

## Draft Recovery Design

Draft persistence is intentionally redundant:

- Room stores a single `report_drafts` row with weather snapshot JSON, notes, image paths, file sizes, and update time.
- DataStore stores a JSON mirror so a lightweight preference copy survives independently of Room access.
- The selected weather snapshot is serialized at report creation time and never refetched for a draft, so the report keeps the exact chosen weather values.
- Saving creates one final report row, moves temp images into app files, clears the draft, and removes temp leftovers.
- Discarding clears the draft and deletes temp files.

This avoids duplicate report rows because a draft is not a report until `saveReport()` inserts the final Room entity.

## Libraries

- Jetpack Compose + Material 3
- Navigation Compose
- Hilt
- Retrofit + Gson
- OkHttp logging
- Room
- CameraX
- Coil
- Lifecycle ViewModel Compose
- DataStore Preferences
- Kotlin Coroutines

## Main Flows

- Search starts only after more than two characters and is debounced by 400 ms.
- City query results are cached in memory by normalized query.
- Camera uses CameraX `PreviewView` and `ImageCapture`.
- Images are resized and JPEG-compressed into a separate file.
- Saved reports show weather, image, notes, file sizes, and timestamp.

## Screen Recording Checklist

- Search for a city and select a suggestion.
- Confirm current weather details are shown.
- Create a report.
- Capture a photo with the custom CameraX screen.
- Confirm compression stats appear.
- Enter notes.
- Rotate the device or kill and reopen the app, then confirm the draft restores.
- Save the report.
- Open Saved Reports and verify the saved card.
- Start another report and discard it to verify temp cleanup behavior.
