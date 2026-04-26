# PhiReader

Minimal RSVP speed-reading Android app using Kotlin, Jetpack Compose, Room, and Appwrite.

## Project Overview

- Kotlin + Jetpack Compose UI
- MVVM architecture
- Room local database for offline-first storage
- Appwrite backend for auth and sync
- PDF / EPUB / TXT import via Android file picker
- RSVP reader with WPM control, highlight color, and progress persistence

## Setup

1. Open the project in Android Studio.
2. Configure Appwrite constants in `app/src/main/java/com/phireader/data/remote/AppwriteConfig.kt`:
   - `ENDPOINT`
   - `PROJECT_ID`
   - `DATABASE_ID`
   - `COLLECTION_ID`

   Use a single Appwrite collection (for example, `books`) to store both:
   - book progress documents (`type = "book"`)
   - user preferences documents (`type = "preferences"`)

3. Ensure Android Studio uses the Gradle wrapper:
   - `Settings > Build, Execution, Deployment > Gradle`
   - `Use Gradle from: Gradle wrapper`

4. If required, make the wrapper executable:
   ```bash
   chmod +x ./gradlew
   ```

## Run commands

From the project root:

```bash
./gradlew clean assembleDebug
./gradlew installDebug
```

If the wrapper jar is missing, generate it with a local Gradle installation:

```bash
gradle wrapper --gradle-version 8.2.1
```

Then run again with `./gradlew`.

## Notes

- The app supports offline-first operation with Room as the source of truth.
- Appwrite sync is optional and requires a valid Appwrite project setup.
- Imported files are stored as URI references only; file contents remain local.

## Android compatibility

- Minimum SDK: 33
- Target SDK: 34

## Support

If you encounter Gradle issues, try:

```bash
./gradlew --stop
rm -rf .gradle
./gradlew clean assembleDebug
```
