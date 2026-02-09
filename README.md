# 📱 Demo App - Complete Android Studio Project

A comprehensive Android application demonstrating modern Android development practices with Kotlin, featuring Firebase integration, local database, Navigation Component, and Material Design UI.

## 📋 Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [Usage Guide](#usage-guide)
- [Dependencies](#dependencies)
- [Requirements](#requirements)
- [Troubleshooting](#troubleshooting)
- [Code Examples](#code-examples)
- [Contributing](#contributing)

## Features

### Architecture
- **Single Activity Architecture** - MainActivity hosts all fragments
- **Navigation Component** - Uses NavGraph for fragment navigation
- **BottomNavigationView** - Integrated with NavController for easy navigation

### Core Features

1. **Firebase Authentication**
   - Email/password authentication
   - Sign in and sign up functionality
   - User profile display

2. **Firebase Realtime Database**
   - CRUD operations (Create, Read, Update, Delete)
   - Real-time data synchronization
   - RecyclerView display with swipe-to-refresh

3. **SQLite Database**
   - Local database using SQLiteOpenHelper
   - Sample table with CRUD methods
   - Data persistence demonstration

4. **RecyclerView with Swipe-to-Refresh**
   - Displays Firebase data
   - Pull-to-refresh functionality
   - Material Design cards

5. **ViewPager2**
   - Three tab fragments
   - TabLayout integration
   - Fragment-based tabs

6. **Local Notifications**
   - NotificationManager integration
   - NotificationChannel setup
   - Custom notification handling

7. **Material Design UI**
   - Modern Material Design components
   - Consistent theming
   - Responsive layouts

## Project Structure

```
app/src/main/java/com/example/demoapp/
├── ui/
│   ├── MainActivity.kt              # Single Activity with NavHostFragment
│   ├── HomeFragment.kt             # RecyclerView + Firebase DB
│   ├── ProfileFragment.kt          # Firebase Auth user info
│   ├── SettingsFragment.kt         # SQLite + Notifications
│   ├── ViewPagerFragment.kt        # ViewPager2 container
│   ├── TabFragment.kt              # Individual tab fragments
│   └── ViewPagerAdapter.kt         # ViewPager2 adapter
├── data/
│   ├── model/
│   │   └── Item.kt                 # Data model
│   └── FirebaseDatabaseHelper.kt   # Firebase DB operations
├── auth/
│   └── FirebaseAuthHelper.kt       # Firebase Auth operations
├── db/
│   └── DatabaseHelper.kt            # SQLite CRUD operations
├── adapters/
│   └── ItemAdapter.kt              # RecyclerView adapter
└── utils/
    └── NotificationHelper.kt       # Notification utilities
```

## Setup Instructions

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK with minimum SDK 23 (Android 6.0)
- Firebase account

### Firebase Setup

1. **Create Firebase Project**
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Create a new project or use an existing one

2. **Add Android App**
   - Click "Add app" and select Android
   - Package name: `com.example.demoapp`
   - Download `google-services.json`

3. **Place google-services.json**
   - Copy `google-services.json` to `app/` directory
   - The file should already be present in the project

4. **Enable Firebase Services**
   - In Firebase Console, go to Authentication
   - Enable "Email/Password" sign-in method
   - Go to Realtime Database
   - Create a new database (start in test mode for development)

5. **Database Rules** (for development)
   ```json
   {
     "rules": {
       ".read": true,
       ".write": true
     }
   }
   ```
   ⚠️ **Warning**: These rules allow anyone to read/write. Use proper security rules for production.

### Build and Run

1. **Open Project**
   ```bash
   # Open Android Studio
   # File > Open > Select project directory
   ```

2. **Sync Gradle**
   - Android Studio will automatically sync
   - If not, click "Sync Now" when prompted

3. **Run App**
   - Connect an Android device or start an emulator (API 23+)
   - Click Run button or press `Shift+F10`

## Usage Guide

### Home Fragment
- **View Items**: Displays items from Firebase Realtime Database
- **Swipe to Refresh**: Pull down to refresh the list
- **Add Item**: Tap the FAB to add a new item to Firebase

### Profile Fragment
- **Sign In**: Tap "Sign In" button to authenticate
- **Create Account**: Use "Create Account" option in sign-in dialog
- **View Profile**: After signing in, see your email and user ID
- **Sign Out**: Tap "Sign Out" to sign out

### Settings Fragment
- **SQLite Operations**:
  - **Add Sample Data**: Adds 3 sample items to local SQLite database
  - **View Data**: Shows all items in the database
  - **Clear Data**: Deletes all items from the database
- **Notifications**:
  - **Trigger Notification**: Sends a test local notification

### ViewPager Fragment
- Navigate through 3 tabs using the TabLayout
- Each tab displays different content

## Dependencies

### Core Android
- AndroidX Core KTX
- AndroidX AppCompat
- Material Design Components
- ConstraintLayout

### Navigation
- Navigation Component (Fragment & UI)

### Firebase
- Firebase Authentication
- Firebase Realtime Database
- Firebase Analytics

### UI Components
- ViewPager2
- RecyclerView
- SwipeRefreshLayout

### Other
- Lifecycle Components
- Fragment KTX

## Minimum Requirements

- **Minimum SDK**: 23 (Android 6.0 Marshmallow)
- **Target SDK**: 36
- **Compile SDK**: 36
- **Kotlin**: Latest stable version
- **Gradle**: 9.0.0+

## Permissions

The app requires the following permissions:
- `INTERNET` - For Firebase connectivity
- `POST_NOTIFICATIONS` - For local notifications (Android 13+)

## Troubleshooting

### Firebase Connection Issues
- Ensure `google-services.json` is in the `app/` directory
- Check that Firebase services are enabled in Firebase Console
- Verify internet connection

### Build Errors
- Clean and rebuild: `Build > Clean Project` then `Build > Rebuild Project`
- Invalidate caches: `File > Invalidate Caches / Restart`
- Ensure all dependencies are synced

### Notification Not Showing
- For Android 13+, ensure notification permission is granted
- Check that notification channel is created (done automatically)

### Database Issues
- Firebase: Check database rules in Firebase Console
- SQLite: Database is created automatically on first use

## Code Examples

### Single Activity Architecture
```kotlin
// MainActivity hosts NavHostFragment
val navHostFragment = supportFragmentManager
    .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
val navController = navHostFragment.navController
binding.bottomNavigationView.setupWithNavController(navController)
```

### Firebase Realtime Database
```kotlin
FirebaseDatabaseHelper.addItem(item, onSuccess = { ... }, onFailure = { ... })
FirebaseDatabaseHelper.getItemsOnce(onSuccess = { items -> ... })
```

### SQLite CRUD
```kotlin
databaseHelper.insertItem(item)
databaseHelper.getAllItems()
databaseHelper.updateItem(item)
databaseHelper.deleteItem(itemId)
```

### Local Notifications
```kotlin
NotificationHelper.createNotificationChannel(context)
NotificationHelper.showNotification(context, title, message, id)
```

## 🏗️ Architecture Overview

This project follows the **Single Activity Architecture** pattern:

```
MainActivity (Single Activity)
    └── NavHostFragment
        ├── HomeFragment (Firebase DB + RecyclerView)
        ├── ProfileFragment (Firebase Auth)
        ├── SettingsFragment (SQLite + Notifications)
        └── ViewPagerFragment (ViewPager2 with 3 tabs)
```

## 🔧 Technical Details

### Build Configuration
- **Build Tool**: Gradle 9.0.0+
- **Kotlin Version**: Latest stable
- **Compile SDK**: 36
- **Target SDK**: 36
- **Min SDK**: 23 (Android 6.0 Marshmallow)

### Key Libraries
- **Firebase BOM**: 34.9.0 (manages Firebase library versions)
- **Navigation Component**: 2.7.6
- **ViewPager2**: 1.1.0
- **Material Design**: 1.10.0

## 📝 File Structure Details

### Layout Files
- `activity_main.xml` - Main activity with NavHostFragment and BottomNavigationView
- `fragment_home.xml` - Home screen with RecyclerView and SwipeRefreshLayout
- `fragment_profile.xml` - Profile screen with user info cards
- `fragment_settings.xml` - Settings screen with SQLite and notification controls
- `fragment_viewpager.xml` - ViewPager2 container with TabLayout
- `fragment_tab.xml` - Individual tab fragment layout
- `item_recycler_view.xml` - RecyclerView item card layout
- `dialog_add_item.xml` - Dialog for adding new items
- `dialog_sign_in.xml` - Authentication dialog

### Navigation
- `nav_graph.xml` - Navigation graph defining all routes
- `bottom_nav_menu.xml` - Bottom navigation menu items

## 🚀 Quick Start

1. **Clone or download the project**
2. **Open in Android Studio**
3. **Add your `google-services.json`** to the `app/` directory
4. **Sync Gradle**
5. **Run the app**

## 🧪 Testing

### Firebase Testing
- Create test accounts in Firebase Console
- Add test data to Realtime Database
- Verify authentication flow

### SQLite Testing
- Use "Add Sample Data" button in Settings
- Verify data persistence after app restart
- Test CRUD operations

## 📚 Learning Resources

This project demonstrates:
- Modern Android architecture patterns
- Firebase integration best practices
- Local database management
- Material Design implementation
- Navigation Component usage
- ViewPager2 implementation

## 🤝 Contributing

This is a demonstration project. Feel free to:
- Fork the repository
- Submit issues
- Create pull requests
- Use as a learning resource

## ⚠️ Important Notes

1. **Firebase Configuration**: Make sure to replace `google-services.json` with your own Firebase project configuration
2. **Database Rules**: The provided database rules are for development only. Implement proper security rules for production
3. **API Keys**: Never commit API keys or sensitive information to version control
4. **Permissions**: The app requests notification permission at runtime for Android 13+

## 🐛 Known Issues

- None currently. If you find any issues, please report them.

## 📸 Screenshots

_Add screenshots of your app here to showcase the UI_

## 📄 License

This project is provided as-is for educational and demonstration purposes.

## 👨‍💻 Author

Created as a complete Android Studio project demonstrating modern Android development practices.

---

**Built with ❤️ using Kotlin and AndroidX**
