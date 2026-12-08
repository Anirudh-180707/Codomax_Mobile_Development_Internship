
package com.example.cloudconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView textProfileName;
    private TextView textProfileEmail;
    private TextView textProfileStatus;
    private Button buttonLogout;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Initialize UI components
        textProfileName = findViewById(R.id.textProfileName);
        textProfileEmail = findViewById(R.id.textProfileEmail);
        textProfileStatus = findViewById(R.id.textProfileStatus);
        buttonLogout = findViewById(R.id.buttonLogout);

        // Load user profile
        loadUserProfile();

        // Logout button
        buttonLogout.setOnClickListener(view -> logoutUser());
    }

    private void loadUserProfile() {

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(
                    this,
                    "Please login first",
                    Toast.LENGTH_SHORT
            ).show();

            openLoginScreen();
            return;
        }

        String userId = currentUser.getUid();
        String email = currentUser.getEmail();

        textProfileEmail.setText(
                "Email: " + (email != null ? email : "Not available")
        );

        textProfileStatus.setText("Authentication: Connected");

        // Retrieve profile information from Firestore
        firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        String name = document.getString("name");

                        textProfileName.setText(
                                "Name: " +
                                        (name != null ? name : "Not available")
                        );

                    } else {

                        textProfileName.setText("Name: Not available");
                    }
                })
                .addOnFailureListener(e -> {

                    textProfileName.setText("Name: Unable to load");

                    Toast.makeText(
                            this,
                            "Profile loading failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void logoutUser() {

        firebaseAuth.signOut();

        Toast.makeText(
                this,
                "Logged out successfully!",
                Toast.LENGTH_SHORT
        ).show();

        Intent intent = new Intent(
                ProfileActivity.this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void openLoginScreen() {

        Intent intent = new Intent(
                ProfileActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
