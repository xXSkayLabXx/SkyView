# SkyView

Open the project in Android Studio with the Android 37 SDK installed. To enable
WeatherAPI requests, add the following entry to the ignored root file
`local.properties` alongside your existing SDK settings.

```properties
WEATHER_API_KEY=your_weatherapi_key
```

Rebuild after changing the key. Missing or blank keys allow offline startup
and return a configuration failure before any weather request is sent.
Keep local.properties, generated sources and build outputs private. The key
can be extracted from a distributed APK.

Run `./gradlew testDebugUnitTest assembleDebug` locally and
`./gradlew connectedDebugAndroidTest` with a device or emulator.
