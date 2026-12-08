# Module 03 – App Logic & Local Data

## Project: Expense Tracker – Android Application

### Overview

Expense Tracker is an Android application developed using Java and XML in Android Studio. It allows users to record and manage their daily expenses, organize transactions by category, calculate total spending, and delete unwanted entries.

The application uses SQLite for local data storage, allowing expense records to remain available even after the application is closed and reopened.

### Objectives

- Understand Android application logic using Java.
- Implement local database storage using SQLite.
- Perform CRUD operations on expense records.
- Organize expenses using categories.
- Calculate total expenses dynamically.
- Implement category-based filtering.
- Design a user-friendly interface using XML.

### Features

1. **Add Expenses** – Add expenses by entering a title, amount, and category.
2. **Expense Categories** – Organize expenses into Food, Travel, Shopping, Education, Entertainment, and Other.
3. **View Transactions** – Display saved expenses with their titles, amounts, categories, and dates.
4. **Automatic Total Calculation** – Calculate and display the total amount of all recorded expenses.
5. **Transaction Count** – Display the total number of recorded transactions.
6. **Category Filtering** – Filter expenses based on their selected category or view all transactions.
7. **Delete Expenses** – Remove unwanted transactions with a confirmation dialog.
8. **Input Validation** – Prevent empty titles, invalid amounts, zero amounts, and negative amounts.
9. **Local Data Persistence** – Store expense records in an SQLite database so they remain available after restarting the application.

### Technologies Used

- **Programming Language:** Java
- **UI Design:** XML
- **IDE:** Android Studio
- **Database:** SQLite
- **Platform:** Android
- **Database Management:** SQLiteOpenHelper

### Project Structure

```text
Module-03-App-Logic-Local-Data/
│
├── README.md
│
├── ExpenseTracker/
│   ├── app/
│   │   └── src/
│   │       └── main/
│   │           ├── java/
│   │           │   └── com/example/expensetracker/
│   │           │       ├── MainActivity.java
│   │           │       ├── Expense.java
│   │           │       └── DatabaseHelper.java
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
├── SCREENSHOTS_AND_DEMO/
│   ├── Module_03_Expense_Tracker_Demo.mp4
│   ├── 01_Home_Screen.png
│   ├── 02_Added_Expenses.png
│   ├── 03_Category_Filter.png
│   └── 04_Delete_Expense.png
│
└── Documentation/
    └── Testing-Documentation.md
```

*Note: The actual Gradle filenames may use `.gradle` or `.gradle.kts`, depending on the project configuration.*

### Database Design

The application uses an SQLite database named `ExpenseTracker.db`.

**Table: expenses**

| Column | Data Type | Description |
|---|---|---|
| id | INTEGER | Primary key for each expense |
| title | TEXT | Name or description of the expense |
| amount | REAL | Expense amount |
| category | TEXT | Expense category |
| date | TEXT | Date on which the expense was recorded |

### How to Run the Application

1. Clone or download this repository.
2. Open Android Studio.
3. Select **Open** and choose the `ExpenseTracker` project folder.
4. Allow Gradle to sync.
5. Start an Android emulator or connect an Android device.
6. Click the **Run** button.
7. The Expense Tracker application will launch on the device.

### Testing

The following functionalities can be tested:

| Test | Expected Result |
|---|---|
| Add a valid expense | Expense is saved and displayed |
| Enter an empty title | Validation message is displayed |
| Enter an empty amount | Validation message is displayed |
| Enter zero or a negative amount | Invalid amount is rejected |
| Add expenses from different categories | Each expense is assigned to its selected category |
| Select a category filter | Only matching transactions are displayed |
| Select All | All transactions are displayed |
| Delete an expense | Confirmation is requested before deletion |
| Add or delete an expense | Total expense amount is recalculated |
| Restart the application | Previously saved expenses are restored |

### Sample Test Data

| Expense | Amount | Category |
|---|---:|---|
| Lunch | ₹150 | Food |
| Bus Pass | ₹500 | Travel |
| Headphones | ₹1,200 | Shopping |
| Java Course | ₹799 | Education |
| Movie Ticket | ₹250 | Entertainment |

**Expected total:** ₹2,899.00

**Expected transaction count:** 5

### Learning Outcomes

Through this module, I gained practical experience in:

- Implementing application logic using Java.
- Designing Android interfaces using XML.
- Creating and managing SQLite databases.
- Performing database operations using SQLiteOpenHelper.
- Implementing CRUD operations.
- Retrieving and filtering database records.
- Performing dynamic calculations.
- Validating user input.
- Maintaining persistent local application data.

### Project Information

**Internship:** Codomax – Mobile Development Internship  
**Module:** 03 – App Logic & Local Data  
**Project Name:** Expense Tracker  
**Platform:** Android  
**Status:** Completed

---

*Developed as part of the Codomax Mobile Development Internship.*
