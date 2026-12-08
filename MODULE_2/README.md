# Module 02 – UI Development & Navigation

## Project: TaskFlow – Mobile To-Do Application

### Overview
TaskFlow is a simple Android To-Do application developed using **Java and XML** in Android Studio. It helps users manage daily tasks by allowing them to add, categorize, complete, filter, and delete tasks.

The application also stores task information locally, ensuring that tasks remain available after closing and reopening the app.

### Objectives
- Understand Android UI development using XML.
- Implement application logic using Java.
- Handle user interactions and input validation.
- Organize tasks using categories.
- Store application data locally.
- Create a simple and user-friendly interface.

### Features

1. **Add Tasks** – Add new tasks by entering a task title.
2. **Task Categories** – Organize tasks into Personal, Study, and Work categories.
3. **Mark Tasks as Completed** – Mark tasks as completed using checkboxes.
4. **Delete Tasks** – Remove tasks with a confirmation dialog.
5. **Category Filtering** – Filter tasks by category or view all tasks.
6. **Progress Tracking** – View task completion progress.
7. **Input Validation** – Prevent users from adding tasks with empty titles.
8. **Local Data Persistence** – Save tasks using SharedPreferences and JSON so they remain available after restarting the app.

### Technologies Used
- **Programming Language:** Java
- **UI Design:** XML
- **IDE:** Android Studio
- **Local Storage:** SharedPreferences
- **Data Format:** JSON
- **Platform:** Android

### Project Structure

```text
Module-02-UI-Development-Navigation/
│
├── README.md
│
├── TaskFlow/
│   ├── app/
│   │   └── src/
│   │       └── main/
│   │           ├── java/
│   │           │   └── com/example/taskflow/
│   │           │       └── MainActivity.java
│   │           │
│   │           ├── res/
│   │           │   └── layout/
│   │           │       └── activity_main.xml
│   │           │
│   │           └── AndroidManifest.xml
│   │
│   ├── gradle/
│   ├── build.gradle
│   ├── settings.gradle
│   ├── gradlew
│   └── gradlew.bat
│
├── SCREENSHOTS_MODULE2/
│
└── Documentation/
    └── Testing-Documentation.md
```

*Note: The actual Gradle filenames may use `.gradle` or `.gradle.kts`, depending on the project configuration.*

### How to Run the Application

1. Clone or download this repository.
2. Open Android Studio.
3. Select **Open** and choose the `TaskFlow` project folder.
4. Allow Gradle to sync.
5. Start an Android emulator or connect an Android device.
6. Click the **Run** button.
7. The TaskFlow application will launch on the device.

### Testing

The following functionalities can be tested:

| Test | Expected Result |
|---|---|
| Add a task | Task appears in the list |
| Add an empty task | Validation message is displayed |
| Select a category | Task is assigned to that category |
| Complete a task | Completion status is updated |
| Delete a task | Confirmation is requested before deletion |
| Filter tasks | Only matching tasks are displayed |
| Restart the application | Previously saved tasks are restored |

### Learning Outcomes

Through this module, I gained practical experience
