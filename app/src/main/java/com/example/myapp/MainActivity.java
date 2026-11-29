package com.example.myapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private EditText username;
    private EditText password;
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DBHelper(this);

        username = findViewById(R.id.username);
        password = findViewById(R.id.password);

        Button loginButton = findViewById(R.id.loginButton);
        Button cancelButton = findViewById(R.id.cancelButton);
        TextView createAccount = findViewById(R.id.createAccount);

        loginButton.setOnClickListener(view -> validateLogin());

        cancelButton.setOnClickListener(view -> resetForm());

        createAccount.setOnClickListener(view ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void validateLogin() {
        String usernameText = username.getText().toString().trim();
        String passwordText = password.getText().toString().trim();

        if (usernameText.isEmpty()) {
            username.setError("Username is required");
            username.requestFocus();
            return;
        }

        if (passwordText.isEmpty()) {
            password.setError("Password is required");
            password.requestFocus();
            return;
        }

        if (!db.userExists(usernameText)) {
            new AlertDialog.Builder(this)
                    .setTitle("Login failed")
                    .setMessage("No account found. Please register first.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        if (!db.checkUser(usernameText, passwordText)) {
            password.setError("Wrong password");
            password.requestFocus();
            return;
        }

        if (!db.isActive(usernameText)) {
            new AlertDialog.Builder(this)
                    .setTitle("Login failed")
                    .setMessage("Your account is deactivated.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("username", usernameText);
        startActivity(intent);
        finish();
    }

    private void resetForm() {
        username.setText("");
        password.setText("");
        username.setError(null);
        password.setError(null);
        username.requestFocus();
    }
}