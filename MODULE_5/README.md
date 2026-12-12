# CampusBite – Advanced Mobile Development

**CampusBite** is an Android-based food ordering application developed as part of **Module 05 – Advanced Mobile Development** under the **Codomax Mobile Development Internship**.

The application demonstrates advanced Android development concepts, including state management, local data persistence, notifications, runtime permissions, location services, camera and gallery integration, error handling, and performance profiling.

---

## Project Information

| Field | Details |
|---|---|
| Project Name | CampusBite |
| Module | Module 05 – Advanced Mobile Development |
| Internship | Codomax Mobile Development Internship |
| Platform | Android |
| Programming Language | Java |
| UI Design | XML |
| IDE | Android Studio |
| Minimum SDK | Android 7.0 (API 24) |
| Compile SDK | API 37 |
| Target SDK | API 37 |
| Package Name | `com.example.campusbite` |
| Build System | Gradle (Kotlin DSL) |
| Version | 1.0 |

---

## Project Overview

CampusBite is a campus-oriented food ordering application that allows users to browse food items, add products to a shopping cart, manage quantities, and place orders.

The application also integrates Android device capabilities such as notifications, location services, camera access, and gallery selection.

It was developed to apply the concepts covered in the Advanced Mobile Development module through a practical Android application.

## Key Features

### 1. Food Menu
- Browse available food items.
- View food categories such as Meals, Snacks, and Drinks.
- Search interface for finding food items.
- Add popular food items to the cart.
- Sample menu items include:
  - Classic Veg Burger – ₹80
  - Cheese Pizza – ₹120

### 2. Shopping Cart Management
- Add food items to the cart.
- Increase or decrease item quantities.
- Remove individual items.
- Calculate the total price dynamically.
- Clear the entire cart.
- Display an appropriate message when the cart is empty.
- Prevent checkout when no items are available.

### 3. Persistent Cart Storage
- Uses local storage through the `CartManager` implementation.
- Maintains cart information across application restarts.
- Updates cart quantities and totals consistently.

### 4. Order Management
- Generate a unique order ID when an order is placed.
- Display the order amount and order information.
- Maintain the order status.
- Support the following order stages:
  - Order Placed
  - Preparing
  - Ready for Pickup
- Prevent duplicate checkout while an existing order is active.
- Allow a new checkout after the previous order reaches Ready for Pickup.

### 5. Local Order Persistence
- Uses Android SharedPreferences.
- Stores order ID, order amount, and order status.
- Restores the saved order information when the application is reopened.

### 6. Notification Integration
- Uses Android notification channels and NotificationCompat.
- Displays notifications for important order updates:
  - Order Confirmed
  - Preparing Your Order
  - Order Ready for Pickup
- Requests notification permission on Android 13 and later.
- Handles notification permission checks before displaying notifications.

### 7. Location Services
- Integrates Android LocationManager.
- Requests coarse and fine location permissions.
- Retrieves available location coordinates.
- Displays latitude and longitude.
- Handles denied permissions, disabled location services, and unavailable providers.
- Uses location updates while the relevant activity is active.

### 8. Gallery Integration
- Allows users to select images from the device gallery.
- Uses Android Activity Result APIs.
- Displays the selected image inside the application.
- Uses the system image picker rather than requiring broad gallery access.

### 9. Camera Integration
- Allows users to capture a photo using the device camera.
- Uses the Android Activity Result API with `TakePicturePreview()`.
- Displays the captured preview inside the application.
- Handles successful capture and cancellation.

**Note:** Camera integration uses a preview bitmap. It is not intended as a full-resolution photo capture or permanent photo-storage feature.

### 10. Error Handling
- Handles runtime permission denial.
- Handles empty-cart checkout attempts.
- Handles unavailable location providers.
- Handles disabled location services.
- Prevents duplicate order placement.
- Provides user feedback through Toast messages and on-screen information.
- Uses permission checks and exception handling to improve application stability.

### 11. Performance Profiling
Application performance was inspected using Android Studio Profiler.

The following values were observed during one profiling snapshot:

| Metric | Observed Value |
|---|---:|
| Total Memory | 73.3 MB |
| Java Memory | 10.7 MB |
| Native Memory | 17.6 MB |
| Stack Memory | 1 MB |
| Code Memory | 26.4 MB |
| CPU Usage | 0% at the observed idle snapshot |
| Threads | 42 |

Memory and CPU usage can vary depending on application activity, emulator conditions, and background processes. These values represent an observed profiling snapshot rather than fixed application requirements.

### 12. Build Configuration
- Configured minimum SDK as API 24.
- Configured target and compile SDK as API 37.
- Used Gradle Kotlin DSL.
- Configured a release build type.
- Enabled release optimization settings.
- Successfully generated an unsigned release APK.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Application logic |
| XML | Android UI layouts |
| Android Studio | Development environment |
| Android SDK | Android platform APIs |
| Gradle Kotlin DSL | Build configuration |
| SharedPreferences | Persistent order information |
| CartManager | Cart state management |
| NotificationCompat | Notifications |
| LocationManager | Device location |
| Activity Result API | Gallery and camera integration |
| Android Studio Profiler | Performance monitoring |
| Git and GitHub | Version control and project hosting |

---

## Application Permissions

The application uses the following Android permissions:

| Permission | Purpose |
|---|---|
| `POST_NOTIFICATIONS` | Display order notifications on Android 13 and later |
| `ACCESS_COARSE_LOCATION` | Access approximate location |
| `ACCESS_FINE_LOCATION` | Access precise location |

Notification and location permissions are requested at runtime where required.

The camera feature launches the system camera through the Activity Result API, so the application does not directly request camera permission for the implemented preview-capture workflow.

---

## Project Structure

The main project structure is organized as follows:

```text
CampusBite/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       │
│   │       ├── java/
│   │       │   └── com/
│   │       │       └── example/
│   │       │           └── campusbite/
│   │       │               │
│   │       │               ├── MainActivity.java
│   │       │               ├── CartActivity.java
│   │       │               ├── ImageActivity.java
│   │       │               ├── CartManager.java
│   │       │               └── NotificationHelper.java
│   │       │
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   │   ├── activity_main.xml
│   │       │   │   ├── activity_cart.xml
│   │       │   │   └── activity_image.xml
│   │       │   │
│   │       │   ├── drawable/
│   │       │   ├── mipmap/
│   │       │   └── values/
│   │       │       ├── colors.xml
│   │       │       ├── strings.xml
│   │       │       └── themes.xml
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   ├── build.gradle.kts
│   └── proguard-rules.pro
│
├── gradle/
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── settings.gradle.kts
│
└── README.md
```

*The structure above represents the main application files. Additional resource and configuration files may be present in the project.*

---

## Installation and Setup

### Prerequisites

- Android Studio
- Android SDK API 37
- JDK 17
- Android Emulator or a physical Android device
- Gradle support configured through the project wrapper

### Steps to Run

**1. Clone the repository**

```bash
git clone https://github.com/YOUR_USERNAME/CampusBite.git
```

**2. Open the project**

Open Android Studio and select:

```text
File → Open → CampusBite
```

**3. Allow Gradle synchronization**

Wait for Android Studio to finish downloading dependencies and synchronizing the project.

**4. Configure an emulator**

Use an Android emulator running API 24 or later, or connect a compatible physical Android device.

**5. Run the application**

Select the `app` configuration and click the Run button.

---

## Testing and Validation

The following application features were tested during development:

| Test Case | Expected Result | Status |
|---|---|---|
| Launch application | Home screen displayed | Passed |
| Add burger to cart | Item added successfully | Passed |
| Add pizza to cart | Item added successfully | Passed |
| Increase/decrease quantity | Quantity updated | Passed |
| Remove cart item | Item removed | Passed |
| Calculate cart total | Total updated dynamically | Passed |
| Restart application | Cart information retained | Passed |
| Checkout with empty cart | Checkout prevented | Passed |
| Place an order | Unique order ID generated | Passed |
| Restore order information | Saved order displayed | Passed |
| Duplicate checkout protection | Active order prevents another checkout | Passed |
| Order status updates | Status updated successfully | Passed |
| Order notifications | Notifications displayed | Passed |
| Location permission handling | Permission response handled | Passed |
| Display coordinates | Location information displayed when available | Passed |
| Gallery selection | Selected image displayed | Passed |
| Camera capture | Captured preview displayed | Passed |
| Error handling | Relevant errors handled without crashing in tested cases | Passed |
| Performance profiling | Application monitored using Profiler | Completed |
| Release build | Unsigned release APK generated | Completed |

*Testing results describe the features verified during development. Device-specific behaviour may vary.*

---

## Build Configuration and APK

A release build was generated successfully using Android Studio.

To generate the release APK:

1. Open the CampusBite project in Android Studio.
2. Navigate to **Build**.
3. Select **Generate App Bundles or APKs**.
4. Select **Generate APKs**.
5. Choose the release build variant if prompted.
6. Wait for the build process to complete.

The generated APK is:

```text
app-release-unsigned.apk
```

Typical output location:

```text
app/build/outputs/apk/release/app-release-unsigned.apk
```

**Important:** The generated APK is unsigned. It must be signed before normal distribution or installation workflows that require a signed release package.

---

## Learning Outcomes

Through this module and the development of CampusBite, the following concepts were practised:

- Managing application state across activities.
- Implementing persistent local application data.
- Working with Android notification channels.
- Requesting and handling runtime permissions.
- Retrieving location coordinates using Android APIs.
- Integrating the device gallery and camera.
- Using Activity Result APIs.
- Implementing checkout and order-status workflows.
- Handling invalid operations and runtime errors.
- Monitoring memory and CPU usage through Android Studio Profiler.
- Configuring and generating Android release builds.
- Organizing an Android application using Java and XML.

---

## Challenges Faced

Some of the main development challenges included:

- Resolving activity declaration and navigation issues.
- Maintaining cart information across application restarts.
- Implementing order persistence using SharedPreferences.
- Preventing duplicate checkout operations.
- Handling runtime notification and location permissions.
- Managing location availability and permission denial.
- Integrating gallery and camera functionality.
- Testing notifications and device features using an Android emulator.
- Understanding memory usage and CPU behaviour through Android Studio Profiler.
- Generating a release APK using Gradle.

These challenges helped strengthen practical Android development and debugging skills.

---

## Future Enhancements

The following features could be considered for future versions:

- Firebase authentication and user profiles.
- Cloud-based food menu and order management.
- Online payment integration.
- Live order tracking.
- Restaurant-side order management dashboard.
- Food images and detailed product descriptions.
- Order history and user-specific preferences.
- Persistent full-resolution camera image storage.
- Improved search and category filtering.
- Backend integration with a database.

These are proposed enhancements and are not part of the currently verified implementation.

---

## Demo

A silent screen-recorded demonstration can be included in the repository to showcase:

1. Application launch and home screen.
2. Food selection and cart management.
3. Checkout and order ID generation.
4. Order status updates and notifications.
5. Location permission and coordinate display.
6. Gallery image selection.
7. Camera photo capture.
8. Final application screen.

**Demo video:** Add the video file or its GitHub repository link here when available.

The demonstration is designed without voice-over, using on-screen labels and transitions to explain the application workflow.

---

## Internship Deliverables

The Module 05 submission includes:

- [x] Android application – CampusBite
- [x] Java source code
- [x] XML layout files
- [x] Cart management and order workflow
- [x] Notifications and runtime permissions
- [x] Location integration
- [x] Camera and gallery integration
- [x] Error handling
- [x] Performance profiling
- [x] Release APK generation
- [x] Learning notes
- [ ] Silent demo video
- [ ] GitHub repository submission
- [ ] LinkedIn completion post

---

## References and Documentation

The following official resources were useful during development:

- [Android Developers – Documentation](https://developer.android.com/docs)
- [Android Developers – Activities](https://developer.android.com/guide/components/activities)
- [Android Developers – Activity Result APIs](https://developer.android.com/training/basics/intents/result)
- [Android Developers – Runtime Permissions](https://developer.android.com/training/permissions/requesting)
- [Android Developers – Notifications](https://developer.android.com/develop/ui/views/notifications)
- [Android Developers – Location Services](https://developer.android.com/develop/sensors-and-location/location)
- [Android Developers – SharedPreferences](https://developer.android.com/training/data-storage/shared-preferences)
- [Android Developers – Android Studio Profiler](https://developer.android.com/studio/profile)
- [Android Developers – Build Your App](https://developer.android.com/build)

---

## Acknowledgement

Developed as part of **Module 05 – Advanced Mobile Development** under the **Codomax Mobile Development Internship**.

This project provided practical experience in building an Android application while applying advanced mobile development concepts using Java, XML, and Android Studio.

---

**CampusBite – Order Smart. Eat Fresh.**

*Module 05 | Advanced Mobile Development | Codomax Internship*
