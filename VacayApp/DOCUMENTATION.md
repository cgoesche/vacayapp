# VacayApp Documentation

## 1. Maintenance & Developer Setup Guide

This guide provides instructions for developers to set up, build, and maintain the VacayApp.

### Prerequisites
- **Android Studio**: Ladybug or newer recommended.
- **Android SDK**: API Level 36 (Android 15) for compilation.
- **JDK**: Java 11.
- **Min SDK**: 26 (Android 8.0).

### Project Structure
- `com.example.vacayapp.entities`: Data models (`Vacation`, `Excursion`) using Room annotations.
- `com.example.vacayapp.dao`: Room Data Access Objects for database operations.
- `com.example.vacayapp.database`: Database configuration (`VacationDatabaseBuilder`) and the `Repository` pattern.
- `com.example.vacayapp.UI`: Activity classes for user interaction.
- `com.example.vacayapp.adapters`: RecyclerView adapters for lists.
- `com.example.vacayapp.util`: Utility classes like `MyReceiver` for notifications.

### Setting Up the Environment
1.  **Clone the project**: Import the project into Android Studio as a Gradle project.
2.  **Gradle Sync**: Allow Android Studio to sync and download dependencies (Room, Material Components, etc.).
3.  **Virtual Device**: Set up an Android Emulator with at least API 26.

### Build and Run
- Use the **Run** button in Android Studio or execute `./gradlew installDebug` from the terminal.
- The app uses an SQLite database managed by Room. The database file is named `VacayAppDatabase.db`.

### Maintenance Tasks
- **Updating Schema**: If you modify `Vacation.java` or `Excursion.java`, you must increment the version number in `VacationDatabaseBuilder.java` and handle migration or clear the database.
- **Alert Logic**: Notifications are handled via `AlarmManager` and `MyReceiver`. If notification behavior needs adjustment, check `setupAlert` in `VacationDetails` and `ExcursionDetails`.
- **Search Logic**: The filtering and ranking logic is contained within the `filter()` method in `VacationList.java`.

---

## 2. User Guide

Welcome to VacayApp! This guide will help you manage your upcoming trips and activities.

### Home Screen
- When you launch the app, tap **"Explore Vacations"** to view your current list of trips.

### Managing Vacations
- **Add a Vacation**: Tap the floating **"+"** button on the list screen. Fill in the Title, Lodging, and select your dates.
- **Edit a Vacation**: Tap any vacation in the list to open its details. Modify the fields and tap **"Save"**.
- **Delete a Vacation**: Open the details of a vacation and tap **"Remove"**. 
    - *Note*: You cannot delete a vacation that still has planned excursions. You must delete the excursions first.

### Managing Excursions (Activities)
- **Add an Activity**: Inside a Vacation's details, tap **"Add Excursion"**. 
    - *Note*: The activity date must fall within the start and end dates of the vacation.
- **Edit/Delete Activity**: Tap an activity in the list at the bottom of the Vacation Details screen.

### Search and Filter
Use the search bar at the top of the Vacation List to find specific trips:
- **Destination**: Search by trip title or hotel name.
- **Date Range**: Select a start and end date to see trips occurring during that window. Tap **"X"** to clear date filters.
- **Activity**: Type an activity name to find vacations that include that specific excursion.
- **Ranking**: The search results prioritize matches in the trip title over other fields.

### Alerts and Notifications
Never miss a trip or activity!
- **Vacation Alerts**: In Vacation Details, use the **Options Menu (three dots)** to set an alert for the start or end date of your trip.
- **Activity Alerts**: In Excursion Details, use the **Options Menu** to set an alert for the specific day of your activity.

### Sharing
- To share your trip plans, open a Vacation's details and select **"Share Details"** from the options menu. This will generate a text summary you can send via email or messaging apps.
