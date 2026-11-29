package com.example.myapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends Activity {

    private EditText fullName;
    private EditText email;
    private EditText username;
    private EditText password;
    private EditText confirmPassword;
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DBHelper(this);

        fullName = findViewById(R.id.fullName);
        email = findViewById(R.id.email);
        username = findViewById(R.id.registerUsername);
        password = findViewById(R.id.registerPassword);
        confirmPassword = findViewById(R.id.confirmPassword);

        Button registerButton = findViewById(R.id.registerButton);
        TextView backToLogin = findViewById(R.id.backToLogin);

        registerButton.setOnClickListener(view -> registerAccount());
        backToLogin.setOnClickListener(view -> finish());
    }

    private void registerAccount() {
        String nameText = fullName.getText().toString().trim();
        String emailText = email.getText().toString().trim();
        String usernameText = username.getText().toString().trim();
        String passwordText = password.getText().toString().trim();
        String confirmText = confirmPassword.getText().toString().trim();

        if (nameText.isEmpty()) {
            fullName.setError("Full name is required");
            fullName.requestFocus();
            return;
        }

        if (emailText.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
            email.setError("Enter a valid email");
            email.requestFocus();
            return;
        }

        if (usernameText.isEmpty()) {
            username.setError("Username is required");
            username.requestFocus();
            return;
        }

        if (passwordText.length() < 4) {
            password.setError("Password must be at least 4 characters");
            password.requestFocus();
            return;
        }

        if (!passwordText.equals(confirmText)) {
            confirmPassword.setError("Passwords do not match");
            confirmPassword.requestFocus();
            return;
        }

        if (db.registerUser(nameText, emailText, usernameText, passwordText)) {
            Toast.makeText(this, "Account created. Please login.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            new AlertDialog.Builder(this)
                    .setTitle("Registration failed")
                    .setMessage("User already existed")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }
}