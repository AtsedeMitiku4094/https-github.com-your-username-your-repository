package com.example.myapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class HomeActivity extends Activity {

    private DBHelper db;
    private LinearLayout usersContainer;
    private String currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = new DBHelper(this);

        currentUser = getIntent().getStringExtra("username");
        if (currentUser == null) {
            currentUser = "";
        }

        TextView loggedInUser = findViewById(R.id.loggedInUser);
        Button logoutButton = findViewById(R.id.logoutButton);
        usersContainer = findViewById(R.id.usersContainer);

        loggedInUser.setText("Logged in as: " + currentUser);
        logoutButton.setOnClickListener(view -> logout());

        loadUsers();
    }

    private void loadUsers() {
        usersContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        Cursor cursor = db.getAllUsers();

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String fullName = cursor.getString(1);
            String email = cursor.getString(2);
            String user = cursor.getString(3);
            int status = cursor.getInt(4);

            View row = inflater.inflate(R.layout.item_user, usersContainer, false);

            TextView itemName = row.findViewById(R.id.itemName);
            TextView itemStatus = row.findViewById(R.id.itemStatus);
            TextView itemUsername = row.findViewById(R.id.itemUsername);
            TextView itemEmail = row.findViewById(R.id.itemEmail);
            Button updateButton = row.findViewById(R.id.updateButton);
            Button toggleButton = row.findViewById(R.id.toggleButton);

            boolean isSelf = user.equals(currentUser);

            itemName.setText(isSelf ? fullName + " (You)" : fullName);
            itemUsername.setText("Username: " + user);
            itemEmail.setText(email);

            if (status == 1) {
                itemStatus.setText("Active");
                itemStatus.setTextColor(Color.parseColor("#12B76A"));
                toggleButton.setText("Deactivate");
                toggleButton.setTextColor(Color.parseColor("#D92D20"));
            } else {
                itemStatus.setText("Inactive");
                itemStatus.setTextColor(Color.parseColor("#D92D20"));
                toggleButton.setText("Activate");
                toggleButton.setTextColor(Color.parseColor("#12B76A"));
            }

            if (isSelf) {
                toggleButton.setEnabled(false);
                toggleButton.setAlpha(0.4f);
            }

            toggleButton.setOnClickListener(view -> {
                db.setStatus(id, status == 1 ? 0 : 1);
                loadUsers();
            });

            updateButton.setOnClickListener(view -> showUpdateDialog(id, fullName, email));

            usersContainer.addView(row);
        }

        cursor.close();
    }

    private void showUpdateDialog(int id, String fullName, String email) {
        int pad = (int) (20 * getResources().getDisplayMetrics().density);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, 0);

        EditText nameInput = new EditText(this);
        nameInput.setHint("Full name");
        nameInput.setText(fullName);

        EditText emailInput = new EditText(this);
        emailInput.setHint("Email address");
        emailInput.setText(email);

        layout.addView(nameInput);
        layout.addView(emailInput);

        new AlertDialog.Builder(this)
                .setTitle("Update account")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = nameInput.getText().toString().trim();
                    String newEmail = emailInput.getText().toString().trim();

                    if (newName.isEmpty()) {
                        Toast.makeText(this, "Full name is required", Toast.LENGTH_SHORT).show();
                    } else if (!Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                        Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
                    } else if (db.updateUser(id, newName, newEmail)) {
                        Toast.makeText(this, "Account updated", Toast.LENGTH_SHORT).show();
                        loadUsers();
                    } else {
                        Toast.makeText(this, "Email already used", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logout() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}