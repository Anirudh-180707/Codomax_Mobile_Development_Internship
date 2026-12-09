# Module 4 – CloudConnect

## Project Overview

**CloudConnect** is an Android application developed using Java and XML as part of the Codomax Mobile Development Internship – Module 4.

The application demonstrates mobile app development concepts through Firebase integration, user authentication, cloud database connectivity, and REST API communication.

## Technologies Used

- **Java** – Application logic
- **XML** – Android UI design
- **Android Studio** – Development environment
- **Firebase Authentication** – Email and password authentication
- **Cloud Firestore** – Cloud database for user profile information
- **REST API** – Fetching external data
- **JSON** – API response handling
- **Gradle** – Dependency and build management

## Application Features

### 1. User Authentication
- User registration using name, email, and password
- Login using registered email and password
- Input validation
- Firebase Authentication integration

### 2. User Profile
- Displays user profile information
- Retrieves authenticated user details
- Logout functionality

### 3. Cloud Firestore
- Cloud database integration
- Stores user profile information
- Uses authenticated user IDs to identify profile documents
- Firestore security rules to restrict access to individual user data

### 4. REST API Integration
- Fetches data from an external REST API
- Uses HTTP GET requests
- Parses JSON responses
- Displays retrieved post information
- Handles loading and error states

## REST API Used

**JSONPlaceholder – Posts API**

Endpoint:

https://jsonplaceholder.typicode.com/posts

This API provides sample JSON data for testing REST API integration.

## Firebase Configuration

The application is connected to the Firebase project **CloudConnect**.

Firebase services used:

- Firebase Authentication
- Cloud Firestore

Firebase project console:

https://console.firebase.google.com/project/cloudconnect-b6816/overview

## Project Structure

```text
CloudConnect/
│
├── app/
│   ├── google-services.json
│   └── src/
│       └── main/
│           ├── java/com/example/cloudconnect/
│           │   ├── MainActivity.java
│           │   ├── LoginActivity.java
│           │   ├── RegisterActivity.java
│           │   ├── ProfileActivity.java
│           │   └── ApiActivity.java
│           │
│           ├── res/layout/
│           │   ├── activity_main.xml
│           │   ├── activity_login.xml
│           │   ├── activity_register.xml
│           │   ├── activity_profile.xml
│           │   └── activity_api.xml
│           │
│           └── AndroidManifest.xml
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Useful Documentation and Resources

### Firebase

- [Firebase Console – CloudConnect](https://console.firebase.google.com/project/cloudconnect-b6816/overview)
- [Firebase Android Setup](https://firebase.google.com/docs/android/setup)
- [Firebase Authentication – Android](https://firebase.google.com/docs/auth/android/password-auth)
- [Cloud Firestore Documentation](https://firebase.google.com/docs/firestore)
- [Firestore Android Quickstart](https://firebase.google.com/docs/firestore/quickstart)
- [Firebase Security Rules](https://firebase.google.com/docs/firestore/security/get-started)

### Android Development

- [Android Developers](https://developer.android.com/)
- [Android Studio](https://developer.android.com/studio)
- [Android Java Documentation](https://developer.android.com/develop)

### REST API and JSON

- [JSONPlaceholder](https://jsonplaceholder.typicode.com/)
- [JSONPlaceholder Guide](https://jsonplaceholder.typicode.com/guide/)
- [HTTP URL Connection – Android](https://developer.android.com/reference/java/net/HttpURLConnection)

## Learning Outcomes

Through this module, the project demonstrates:

- Android application development using Java and XML
- Firebase project configuration and integration
- Email/password authentication
- Cloud Firestore database connectivity
- REST API integration using HTTP requests
- JSON parsing and response handling
- Activity navigation and UI validation
- Basic cloud data security using Firestore rules

---

**Project:** CloudConnect  
**Internship:** Codomax Mobile Development Internship  
**Module:** 04  
**Platform:** Android  
**Language:** Java
