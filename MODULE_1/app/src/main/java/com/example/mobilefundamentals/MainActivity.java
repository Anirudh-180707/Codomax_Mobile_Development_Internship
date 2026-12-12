
package com.example.mobilefundamentals;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return insets;
        });

        // MODULE 01: MOBILE APP ECOSYSTEMS

        findViewById(R.id.btnEcosystems).setOnClickListener(v ->
                openTopic(
                        "Mobile App Ecosystems",
                        "1. ANDROID\n\n" +
                                "Android is a mobile operating system developed by Google. " +
                                "It is used in smartphones, tablets, televisions and other devices.\n\n" +

                                "2. iOS\n\n" +
                                "iOS is Apple's mobile operating system, mainly used on iPhones. " +
                                "It provides an integrated ecosystem for Apple devices.\n\n" +

                                "3. NATIVE DEVELOPMENT\n\n" +
                                "Native applications are developed specifically for an operating system. " +
                                "Android applications can be built using Java or Kotlin.\n\n" +

                                "4. CROSS-PLATFORM DEVELOPMENT\n\n" +
                                "Flutter and React Native allow developers to build applications " +
                                "for multiple platforms using a shared codebase.\n\n" +

                                "KEY TAKEAWAY\n\n" +
                                "Android and iOS are two major mobile ecosystems. " +
                                "Developers choose native or cross-platform tools depending on project requirements."
                )
        );

        // MODULE 02: NAVIGATION AND LAYOUTS

        findViewById(R.id.btnNavigation).setOnClickListener(v ->
                openTopic(
                        "Navigation and Layouts",
                        "1. SCREEN NAVIGATION\n\n" +
                                "Navigation allows users to move between different screens of an application. " +
                                "In Android, Intents can be used to open another Activity.\n\n" +

                                "2. UI COMPONENTS\n\n" +
                                "TextViews display text, Buttons respond to user actions, " +
                                "and EditTexts accept user input.\n\n" +

                                "3. LAYOUTS\n\n" +
                                "LinearLayout arranges components horizontally or vertically. " +
                                "ConstraintLayout positions components using constraints. " +
                                "ScrollView allows content to be scrolled.\n\n" +

                                "4. RESPONSIVE DESIGN\n\n" +
                                "Responsive layouts adapt to different screen sizes and orientations. " +
                                "Use dp for layout dimensions and sp for text sizes.\n\n" +

                                "KEY TAKEAWAY\n\n" +
                                "Good navigation and responsive layouts make applications easier to use."
                )
        );

        // MODULE 03: DEVELOPMENT ENVIRONMENT

        findViewById(R.id.btnEnvironment).setOnClickListener(v ->
                openTopic(
                        "Development Environment",
                        "1. ANDROID STUDIO\n\n" +
                                "Android Studio is the official integrated development environment " +
                                "for Android application development.\n\n" +

                                "2. ANDROID SDK\n\n" +
                                "The Android Software Development Kit provides tools and libraries " +
                                "needed to build and test Android applications.\n\n" +

                                "3. ANDROID EMULATOR\n\n" +
                                "An emulator simulates an Android device on your computer. " +
                                "It allows developers to test applications without a physical phone.\n\n" +

                                "4. GRADLE\n\n" +
                                "Gradle is the build system used to compile, package and manage " +
                                "dependencies in Android projects.\n\n" +

                                "KEY TAKEAWAY\n\n" +
                                "A properly configured development environment helps developers " +
                                "build, run and debug applications efficiently."
                )
        );

        // MODULE 04: STATIC UI DESIGN

        findViewById(R.id.btnStatic).setOnClickListener(v ->
                openTopic(
                        "Static UI Design",
                        "1. USER INTERFACE\n\n" +
                                "A User Interface is the visual part of an application " +
                                "through which users interact with it.\n\n" +

                                "2. XML LAYOUTS\n\n" +
                                "Android XML is used to define screen layouts and UI components. " +
                                "Our application uses XML files such as activity_main.xml " +
                                "and activity_topic.xml.\n\n" +

                                "3. DESIGN PRINCIPLES\n\n" +
                                "Use consistent colours, readable typography, suitable spacing " +
                                "and clear visual hierarchy.\n\n" +

                                "4. STATIC SCREENS\n\n" +
                                "A static screen displays predefined content without requiring " +
                                "dynamic data processing or backend integration.\n\n" +

                                "KEY TAKEAWAY\n\n" +
                                "A well-designed static interface provides the foundation " +
                                "for building interactive mobile applications."
                )
        );
    }

    // Opens the topic details screen and sends its content.

    private void openTopic(String title, String description) {

        Intent intent = new Intent(MainActivity.this, TopicActivity.class);

        intent.putExtra("topicTitle", title);
        intent.putExtra("topicDescription", description);

        startActivity(intent);
    }
}
