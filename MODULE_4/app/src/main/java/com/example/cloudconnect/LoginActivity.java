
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

public class LoginActivity extends AppCompatActivity {

    private EditText editLoginEmail;
    private EditText editLoginPassword;

    private Button buttonLoginUser;
    private TextView textGoToRegister;

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance();

        // Initialize UI components
        editLoginEmail = findViewById(R.id.editLoginEmail);
        editLoginPassword = findViewById(R.id.editLoginPassword);

        buttonLoginUser = findViewById(R.id.buttonLoginUser);
        textGoToRegister = findViewById(R.id.textGoToRegister);

        // Login button
        buttonLoginUser.setOnClickListener(v ->
                validateLogin());

        // Registration navigation
        textGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );

            startActivity(intent);
            finish();
        });
    }

    private void validateLogin() {

        String email = editLoginEmail.getText().toString().trim();
        String password = editLoginPassword.getText().toString();

        if (email.isEmpty()) {
            editLoginEmail.setError("Please enter your email");
            editLoginEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editLoginEmail.setError("Enter a valid email address");
            editLoginEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            editLoginPassword.setError("Please enter your password");
            editLoginPassword.requestFocus();
            return;
        }

        loginUser(email, password);
    }

    private void loginUser(String email, String password) {

        buttonLoginUser.setEnabled(false);
        buttonLoginUser.setText("Logging in...");

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                LoginActivity.this,
                                "Login successful!",
                                Toast.LENGTH_SHORT
                        ).show();

                        Intent intent = new Intent(
                                LoginActivity.this,
                                ProfileActivity.class
                        );

                        startActivity(intent);
                        finish();

                    } else {

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login failed";

                        Toast.makeText(
                                LoginActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();

                        buttonLoginUser.setEnabled(true);
                        buttonLoginUser.setText("Login");
                    }
                });
    }
}
