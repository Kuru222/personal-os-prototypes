# Smart Context App

An Android app that records two kinds of context on the phone, location and notifications, and brings them together in a dashboard and a timeline.

## What it does

- **Home screen:** shows the current location with its accuracy, age and source.
- **Dashboard:** shows the latest saved location and how many locations and notifications are saved. It can also delete the history.
- **Unified timeline:** lists locations and notifications together, newest first.
- **Location timeline:** lists every saved location.
- **Notification timeline:** lists notifications received since the user gave access, with the app name, title, text and time.

Everything is stored on the phone in two Room databases.

## How it chooses a location

The engine starts with sources that cost little battery. It stops as soon as one is recent and accurate enough.

1. Location held in memory
2. Android's last known location
3. A passive request, which reuses locations found for other apps
4. A balanced-power request and, if the profile allows it, a GPS request at the same time, for up to 3 seconds

If nothing qualifies, it returns the best location it found, preferring recent ones. If it found none, it returns the last one saved.

| Profile | Maximum age | Target accuracy | GPS |
|---|---|---|---|
| Battery saver | 10 min | 150 m | No |
| Balanced | 2 min | 75 m | No |
| High accuracy | 30 s | 20 m | Yes |
| Navigation | 10 s | 8 m | Yes |

A location may miss the target accuracy by up to 25%. The home screen uses the high accuracy profile, and the dashboard uses balanced.

## Structure

```
Location:       MainActivity -> MainViewModel -> SmartLocationEngine -> LocationRepository -> Room
Notifications:  SmartNotificationListenerService -> NotificationRepository -> Room
Dashboard:      Room -> DashboardRepository -> DashboardViewModel -> DashboardScreen
Timeline:       Room -> TimelineEngine -> TimelineScreen
```

| Package | Contents |
|---|---|
| `location` | Engine, location sources, database and history screen |
| `notification` | Listener service, database and history screen |
| `dashboard` | Dashboard state, repository and screen |
| `context` | Merges locations and notifications into one timeline |

Built with Kotlin, Jetpack Compose, Coroutines, Room and Google Play services location. It needs Android 7.0 (API 24) or later.

## Run it

1. Open this folder in Android Studio and let Gradle sync.
2. Run the app on a phone or an emulator with Google Play services.
3. Allow location access. Then tap **Notification Access** and turn the app on in Android's settings.

## Tests

```
./gradlew testDebugUnitTest
```

On Windows, use `gradlew.bat`. The 8 tests run on a computer with Robolectric, which simulates the phone. They cover how the engine chooses a location, saving a notification, the dashboard, the timeline and clearing the history.

## Limitations

- Battery use and accuracy haven't been measured.
- Notifications can contain private messages and one-time codes. They are stored on the phone without extra encryption.
- The tests use made-up locations. They don't check real GPS behaviour.
