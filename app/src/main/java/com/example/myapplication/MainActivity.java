package com.example.myapplication;

// Imports
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;
import javax.crypto.SecretKey;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText usernameEditText, passwordEditText; // Username and password fields
    Button loginButton, buttonCreateAccount; // Login and Create Account buttons

    // In-memory login attempt limiter
    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCKOUT_TIME = 30 * 60 * 1000; // 30 minutes
    private int failedAttempts = 0;
    private long lockoutEndTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Link buttons and text fields to XML with references
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        buttonCreateAccount = findViewById(R.id.buttonCreateAccount);

        // Login button click listener
        loginButton.setOnClickListener(v -> {
            long currentTime = System.currentTimeMillis();

            // Check if account is locked
            if (currentTime < lockoutEndTime) {
                long remainingTime = (lockoutEndTime - currentTime) / 1000;
                Toast.makeText(MainActivity.this, "Account locked. Try again in " + remainingTime + " seconds.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save user input to variables
            String username = usernameEditText.getText().toString();
            String password = passwordEditText.getText().toString();

            // Input validation
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter all fields.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Retrieve the encrypted password from SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            String storedUsername = sharedPreferences.getString("username", "");
            String storedEncryptedPassword = sharedPreferences.getString("password", "");

            if (storedUsername.equals(username)) {
                try {
                    // Decrypt the stored password
                    SecretKey secretKey = EncryptionUtils.getDefaultSecretKey(); // Use the same key used for encryption
                    String decryptedPassword = EncryptionUtils.decrypt(storedEncryptedPassword, secretKey);

                    // Check if the decrypted password matches the entered password
                    if (decryptedPassword.equals(password)) {
                        Toast.makeText(MainActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                        failedAttempts = 0; // Reset attempts on success

                        // Go to dashboard page
                        Intent intent = new Intent(MainActivity.this, Dashboard.class);
                        startActivity(intent);
                        finish();
                    } else {
                        handleFailedLogin();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(MainActivity.this, "Error decrypting password.", Toast.LENGTH_SHORT).show();
                }
            } else {
                handleFailedLogin();
            }
        });

        // Create Account button click listener
        buttonCreateAccount.setOnClickListener(v -> {
            // Navigate to RegisterActivity when Create Account button is clicked
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    // Handle failed login attempts
    private void handleFailedLogin() {
        failedAttempts++;
        if (failedAttempts >= MAX_ATTEMPTS) {
            lockoutEndTime = System.currentTimeMillis() + LOCKOUT_TIME;
            Toast.makeText(MainActivity.this, "Too many failed attempts. Locked for 30 minutes.", Toast.LENGTH_SHORT).show();
        } else {
            int attemptsLeft = MAX_ATTEMPTS - failedAttempts;
            Toast.makeText(MainActivity.this, "Invalid Credentials. Attempts left: " + attemptsLeft, Toast.LENGTH_SHORT).show();
        }
    }
}
