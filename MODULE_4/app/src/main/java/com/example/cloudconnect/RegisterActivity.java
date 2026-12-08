
package com.example.cloudconnect;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText editName;
    private EditText editEmail;
    private EditText editPassword;

    private Button buttonCreateAccount;
    private TextView textGoToLogin;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Initialize views
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);

        buttonCreateAccount =
                findViewById(R.id.buttonCreateAccount);

        textGoToLogin =
                findViewById(R.id.textGoToLogin);

        // Create account button
        buttonCreateAccount.setOnClickListener(v ->
                validateRegistration());

        // Login navigation
        textGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            ));
            finish();
        });
    }

    private void validateRegistration() {

        String name = editName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString();

        if (name.isEmpty()) {
            editName.setError("Please enter your name");
            editName.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            editEmail.setError("Please enter your email");
            editEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError("Enter a valid email address");
            editEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            editPassword.setError("Please enter a password");
            editPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            editPassword.setError(
                    "Password must contain at least 6 characters"
            );
            editPassword.requestFocus();
            return;
        }

        createFirebaseAccount(name, email, password);
    }

    private void createFirebaseAccount(
            String name,
            String email,
            String password
    ) {

        buttonCreateAccount.setEnabled(false);
        buttonCreateAccount.setText("Creating Account...");

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        String userId = firebaseAuth
                                .getCurrentUser()
                                .getUid();

                        // Prepare user profile data
                        Map<String, Object> userData =
                                new HashMap<>();

                        userData.put("name", name);
                        userData.put("email", email);
                        userData.put(
                                "createdAt",
                                FieldValue.serverTimestamp()
                        );

                        // Save profile in Firestore
                        firestore.collection("users")
                                .document(userId)
                                .set(userData)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(
                                            this,
                                            "Account created successfully!",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    // Open profile screen
                                    Intent intent = new Intent(
                                            RegisterActivity.this,
                                            ProfileActivity.class
                                    );

                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {

                                    Toast.makeText(
                                            this,
                                            "Account created, but profile "
                                                    + "saving failed: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();

                                    buttonCreateAccount.setEnabled(true);
                                    buttonCreateAccount.setText(
                                            "Create Account"
                                    );
                                });

                    } else {

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed";

                        Toast.makeText(
                                this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();

                        buttonCreateAccount.setEnabled(true);
                        buttonCreateAccount.setText(
                                "Create Account"
                        );
                    }
                });
    }
}
