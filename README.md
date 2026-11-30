# Pest Control CRM — Android + Firebase Firestore (DBMS)

An Android Customer Relationship Management (CRM) application built in **Kotlin** with **Firebase Authentication** and **Cloud Firestore** to manage pest control service customers, bookings, infestation details, and service statuses.

## Features

- **Staff Authentication** — Email/password registration and login via Firebase Auth (`SplashActivity` → `MainActivity` / `SignUpActivity`).
- **Customer Registration** — Add customer records with contact details, address, pest type, infestation level, preferred service date picker, notes, and status (`RegisterCustomerActivity`).
- **Customer Dashboard** — Searchable customer list by name, phone, email, city, pest type, or status, with color-coded status chips and refresh/retry states (`CustomerDashboardActivity`, `CustomerAdapter`).
- **Customer Details & Editing** — View, edit, update, and delete customer records (`CustomerDetailActivity`).
- **Offline Persistence** — Cloud Firestore offline persistence enabled (`FirebaseHelper.kt`).
- **Firestore Security Rules** — Authenticated staff access with strict schema, enum, length, and timestamp validation (`firestore.rules`).

## Firestore Data Model (`customers` collection)

| Field | Type | Notes |
|---|---|---|
| `id` | `string` | Firestore document ID |
| `fullName` | `string` | Customer full name (required) |
| `phone` | `string` | Contact phone number (required) |
| `email` | `string` | Customer email address |
| `address` | `string` | Street address |
| `city` | `string` | City |
| `pincode` | `string` | Postal pincode |
| `pestType` | `string` | Service category (e.g. `General Pest Control`, `Termite Control`, etc.) |
| `infestationLevel` | `string` | `Low`, `Medium`, or `High` |
| `preferredDate` | `string` | Scheduled/preferred service date (`dd MMM yyyy`) |
| `notes` | `string` | Special instructions |
| `status` | `string` | `Pending`, `Scheduled`, `Completed`, or `Cancelled` |
| `createdAt` | `number` | Epoch milliseconds (immutable on update) |
| `updatedAt` | `number` | Epoch milliseconds |

## Tech Stack

- **Language:** Kotlin (`1.9.22`)
- **UI:** AndroidX + Material Components (`1.11.0`) + ViewBinding (Light theme)
- **Database & Auth:** Firebase Firestore (`24.10.2`), Firebase Auth (`22.3.1`), Firebase Analytics (`21.6.1`)
- **SDK:** `minSdk 26` (Android 8.0+) | `compileSdk 34` | `targetSdk 34`
- **Build System:** Gradle `8.2` (AGP `8.2.0`)

## Project Structure

```text
PestControlApp/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── firestore.rules
├── gradlew / gradlew.bat
├── gradle/wrapper/
└── app/
    ├── build.gradle
    ├── google-services.json
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/pestcontrolapp/
        │   ├── firebase/FirebaseHelper.kt
        │   ├── model/Customer.kt
        │   ├── ui/
        │   │   ├── SplashActivity.kt
        │   │   ├── MainActivity.kt
        │   │   ├── SignUpActivity.kt
        │   │   ├── CustomerDashboardActivity.kt
        │   │   ├── RegisterCustomerActivity.kt
        │   │   ├── CustomerDetailActivity.kt
        │   │   └── CustomerAdapter.kt
        │   └── utils/
        │       ├── FormatUtils.kt
        │       └── ValidationUtils.kt
        └── res/
```

## Build Locally (Release APK)

Configure JDK 17, Android SDK 34, and the signing environment variables (`RELEASE_KEYSTORE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`), then run:

```powershell
.\gradlew.bat assembleRelease --no-daemon
```
