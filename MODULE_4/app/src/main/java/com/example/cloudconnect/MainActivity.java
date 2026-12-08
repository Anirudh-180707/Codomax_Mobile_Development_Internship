
package com.example.cloudconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private Button buttonLogin;
    private Button buttonRegister;
    private Button buttonApi;
    private Button buttonProfile;
    private TextView textConnectionStatus;

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance();

        // Initialize UI components
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegister = findViewById(R.id.buttonRegister);
        buttonApi = findViewById(R.id.buttonApi);
        buttonProfile = findViewById(R.id.buttonProfile);
        textConnectionStatus =
                findViewById(R.id.textConnectionStatus);

        // Login navigation
        buttonLogin.setOnClickListener(view ->
                startActivity(new Intent(
                        MainActivity.this,
                        LoginActivity.class
                ))
        );

        // Registration navigation
        buttonRegister.setOnClickListener(view ->
                startActivity(new Intent(
                        MainActivity.this,
                        RegisterActivity.class
                ))
        );

        // API integration navigation
        buttonApi.setOnClickListener(view ->
                startActivity(new Intent(
                        MainActivity.this,
                        ApiActivity.class
                ))
        );

        // Profile navigation
        buttonProfile.setOnClickListener(view ->
                startActivity(new Intent(
                        MainActivity.this,
                        ProfileActivity.class
                ))
        );
    }

    @Override
    protected void onStart() {
        super.onStart();

        updateAuthenticationStatus();
    }

    private void updateAuthenticationStatus() {

        FirebaseUser currentUser =
                firebaseAuth.getCurrentUser();

        if (currentUser != null) {

            textConnectionStatus.setText(
                    "Firebase: Connected\n" +
                            "Authentication: Logged in\n" +
                            "User: " + currentUser.getEmail()
            );

        } else {

            textConnectionStatus.setText(
                    "Firebase: Connected\n" +
                            "Authentication: Not logged in"
            );
        }
    }
}
