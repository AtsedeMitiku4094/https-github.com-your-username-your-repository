package com.example.myapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends Activity {

    private static final int REQ_CAMERA = 101;
    private static final int REQ_GALLERY = 102;

    private EditText fullName;
    private EditText email;
    private EditText username;
    private EditText portfolio;
    private EditText github;
    private EditText password;
    private EditText confirmPassword;
    private ImageView profileImage;
    private String photoPath = "";
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DBHelper(this);

        fullName = findViewById(R.id.fullName);
        email = findViewById(R.id.email);
        username = findViewById(R.id.registerUsername);
        portfolio = findViewById(R.id.portfolio);
        github = findViewById(R.id.github);
        password = findViewById(R.id.registerPassword);
        confirmPassword = findViewById(R.id.confirmPassword);
        profileImage = findViewById(R.id.profileImage);

        Button registerButton = findViewById(R.id.registerButton);
        Button cameraButton = findViewById(R.id.cameraButton);
        Button galleryButton = findViewById(R.id.galleryButton);
        TextView backToLogin = findViewById(R.id.backToLogin);
        TextView openSharedPref = findViewById(R.id.openSharedPref);

        registerButton.setOnClickListener(view -> registerAccount());
        cameraButton.setOnClickListener(view -> openCamera());
        galleryButton.setOnClickListener(view -> openGallery());
        backToLogin.setOnClickListener(view -> finish());
        openSharedPref.setOnClickListener(view -> {
            Intent intent = new Intent(this, SharedPrefActivity.class);
            startActivity(intent);
        });
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, REQ_CAMERA);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, REQ_GALLERY);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) {
            return;
        }

        String path = "";
        if (requestCode == REQ_CAMERA && data.getExtras() != null) {
            Bitmap bitmap = (Bitmap) data.getExtras().get("data");
            path = ImageHelper.saveBitmap(this, bitmap);
        } else if (requestCode == REQ_GALLERY && data.getData() != null) {
            path = ImageHelper.saveFromUri(this, data.getData());
        }

        if (path.isEmpty()) {
            Toast.makeText(this, "Could not load picture", Toast.LENGTH_SHORT).show();
        } else {
            photoPath = path;
            ImageHelper.load(profileImage, photoPath);
        }
    }

    private void registerAccount() {
        String nameText = fullName.getText().toString().trim();
        String emailText = email.getText().toString().trim();
        String usernameText = username.getText().toString().trim();
        String portfolioText = portfolio.getText().toString().trim();
        String githubText = github.getText().toString().trim();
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

        if (!portfolioText.isEmpty() && !Patterns.WEB_URL.matcher(portfolioText).matches()) {
            portfolio.setError("Enter a valid link");
            portfolio.requestFocus();
            return;
        }

        if (!githubText.isEmpty() && !Patterns.WEB_URL.matcher(githubText).matches()) {
            github.setError("Enter a valid link");
            github.requestFocus();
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

        if (db.registerUser(nameText, emailText, usernameText,
                portfolioText, githubText, photoPath, passwordText)) {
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