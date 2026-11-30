# Pest Control CRM — Android + Firebase

A complete Android application to **register pest control service customers** and maintain their personal records in **Firebase Firestore**, with Firebase Authentication (email/password) for staff access.

## Features

- **Staff Authentication** — Sign in / sign up with Firebase Auth (email + password).
- **Customer Registration** — Full customer form: name, phone, email, address, city, pincode, pest type, infestation level, preferred service date, notes, and service status.
- **Customer Records (Firestore)** — All records stored in the `customers` collection with offline persistence.
- **Customer List** — Searchable list (name, phone, email, city, pest type) with status chips.
- **Customer Details** — View, edit, update, and delete customers.
- **Material Design** — Modern UI, responsive layouts, validation, progress indicators, and toast feedback.
- **Offline-first** — Firestore persistence keeps records available without network.

## Tech Stack

- Language: Kotlin
- UI: AndroidX + Material Components (ViewBinding)
- Database: Firebase Firestore (offline persistence enabled)
- Auth: Firebase Authentication (email/password)
- Min SDK: 21 | Target SDK: 34

## Project Structure

```
PestControlApp/
├── build.gradle                    # Project-level Gradle
├── settings.gradle
├── gradle.properties
├── google-services.json            # <-- Replace with your real Firebase config
├── app/
│   ├── build.gradle                # App-level Gradle (dependencies, viewBinding)
│   ├── src/main/AndroidManifest.xml
│   ├── src/main/java/com/example/pestcontrolapp/
│   │   ├── model/Customer.kt
│   │   ├── firebase/FirebaseHelper.kt
│   │   ├── utils/ValidationUtils.kt
│   │   └── ui/
│   │       ├── MainActivity.kt             (login)
│   │       ├── SignUpActivity.kt           (register staff)
│   │       ├── CustomerDashboardActivity.kt (list + search + add)
│   │       ├── RegisterCustomerActivity.kt (add customer)
│   │       ├── CustomerDetailActivity.kt   (view/edit/delete)
│   │       └── CustomerAdapter.kt
│   └── src/main/res/               # layouts, values, drawables, menu, xml
```

## Firebase Setup (required before running)

1. **Create a Firebase project**
   - Go to the [Firebase Console](https://console.firebase.google.com/).
   - Add a project and register an Android app with package name `com.example.pestcontrolapp`.

2. **Download `google-services.json`**
   - In the Firebase Console, download `google-services.json` for your Android app.
   - Replace the placeholder file at `PestControlApp/google-services.json` with the real one.

3. **Enable Firebase Authentication**
   - In Firebase Console → Build → Authentication → Sign-in method.
   - Enable **Email/Password**.

4. **Enable Cloud Firestore**
   - In Firebase Console → Build → Firestore Database → Create database.
   - Start in **Test mode** (read/write open) for development. For production, lock it down with security rules.
   - The app writes to the `customers` collection.

5. **Open & run**
   - Open `PestControlApp` in **Android Studio** (Hedgehog 2023.1.1 or newer recommended).
   - Let Gradle sync, then run on an emulator or physical device (API 21+).

## Firestore Security Rules (starter, test mode)

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /customers/{docId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

For production, restrict to the authenticated user's own records and validate fields.

## Notes

- The included `google-services.json` is a placeholder. You must supply your own from the Firebase Console, otherwise Firebase will not initialize.
- No Internet permission issues: `INTERNET` and `ACCESS_NETWORK_STATE` are declared in the manifest.
- Network security config allows only HTTPS to Firebase domains.

## Built With

- Android Gradle Plugin 8.2.0 / Kotlin 1.9.22
- Firebase Firestore 24.10.2, Firebase Auth 22.3.1, Firebase Analytics 21.6.1
- Material Components 1.11.0
