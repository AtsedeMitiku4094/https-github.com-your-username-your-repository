package com.example.myapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private EditText username;
    private EditText password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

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

        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, HomeActivity.class));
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
