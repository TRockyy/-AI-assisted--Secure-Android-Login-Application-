package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import javax.crypto.SecretKey;

public class RegisterActivity extends AppCompatActivity {

    EditText usernameEditText, emailEditText, passwordEditText, confirmPasswordEditText;
    Button createAccountButton;
    ImageButton passwordVisibilityToggle, confirmPasswordVisibilityToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize views
        usernameEditText = findViewById(R.id.editTextUsername);
        emailEditText = findViewById(R.id.editTextEmail);
        passwordEditText = findViewById(R.id.editTextPassword);
        confirmPasswordEditText = findViewById(R.id.editTextConfirmPassword);
        createAccountButton = findViewById(R.id.buttonCreateAccount);
        passwordVisibilityToggle = findViewById(R.id.passwordVisibilityToggle);
        confirmPasswordVisibilityToggle = findViewById(R.id.confirmPasswordVisibilityToggle);

        // Handle password visibility toggle for password field
        passwordVisibilityToggle.setOnClickListener(v -> {
            if (passwordEditText.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                passwordVisibilityToggle.setImageResource(android.R.drawable.ic_menu_close_clear_cancel); // Change to "Hide" icon
            } else {
                passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                passwordVisibilityToggle.setImageResource(android.R.drawable.ic_menu_view); // Change to "Show" icon
            }
        });

        // Handle password visibility toggle for confirm password field
        confirmPasswordVisibilityToggle.setOnClickListener(v -> {
            if (confirmPasswordEditText.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                confirmPasswordVisibilityToggle.setImageResource(android.R.drawable.ic_menu_close_clear_cancel); // Change to "Hide" icon
            } else {
                confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                confirmPasswordVisibilityToggle.setImageResource(android.R.drawable.ic_menu_view); // Change to "Show" icon
            }
        });

        // Create Account Button logic (store encrypted password)
        createAccountButton.setOnClickListener(v -> {
            String username = usernameEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();
            String confirmPassword = confirmPasswordEditText.getText().toString().trim();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(RegisterActivity.this, "Passwords do not match.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                // Encrypt the password
                SecretKey secretKey = EncryptionUtils.getDefaultSecretKey(); // In real-world use, don't hardcode the key!
                String encryptedPassword = EncryptionUtils.encrypt(password, secretKey);

                // Store the username and encrypted password in SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("username", username);
                editor.putString("email", email);
                editor.putString("password", encryptedPassword); // Save encrypted password
                editor.apply();

                Toast.makeText(RegisterActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                finish(); // Close RegisterActivity and return to previous screen
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(RegisterActivity.this, "Error encrypting password.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}