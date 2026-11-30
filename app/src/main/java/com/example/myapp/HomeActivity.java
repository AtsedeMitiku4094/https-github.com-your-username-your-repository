package com.example.myapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

public class HomeActivity extends Activity {

    private DBHelper db;
    private TableLayout usersTable;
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
        usersTable = findViewById(R.id.usersTable);

        loggedInUser.setText("Logged in as: " + currentUser);
        logoutButton.setOnClickListener(view -> logout());

        loadUsers();
    }

    private void loadUsers() {
        usersTable.removeAllViews();

        String[] headers = {"ID", "Photo", "Full name", "Email", "Username",
                "Portfolio", "GitHub", "Status", "Update", "Deactivate"};
        TableRow headerRow = new TableRow(this);
        for (String h : headers) {
            headerRow.addView(cell(h, true), cellParams());
        }
        usersTable.addView(headerRow);

        Cursor cursor = db.getAllUsers();
        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String fullName = cursor.getString(1);
            String email = cursor.getString(2);
            String user = cursor.getString(3);
            String portfolio = safe(cursor.getString(4));
            String github = safe(cursor.getString(5));
            String photo = safe(cursor.getString(6));
            int status = cursor.getInt(7);

            boolean isSelf = user.equals(currentUser);

            TableRow row = new TableRow(this);
            row.addView(cell(String.valueOf(id), false), cellParams());
            row.addView(photoCell(photo), photoParams());
            row.addView(cell(isSelf ? fullName + " (You)" : fullName, false), cellParams());
            row.addView(cell(email, false), cellParams());
            row.addView(cell(user, false), cellParams());
            row.addView(linkCell(portfolio), cellParams());
            row.addView(linkCell(github), cellParams());

            TextView statusView = cell(status == 1 ? "Active" : "Inactive", false);
            statusView.setTextColor(Color.parseColor(status == 1 ? "#12B76A" : "#D92D20"));
            row.addView(statusView, cellParams());

            Button updateButton = new Button(this);
            updateButton.setText("Update");
            updateButton.setAllCaps(false);
            updateButton.setOnClickListener(view ->
                    showUpdateDialog(id, fullName, email, portfolio, github));
            row.addView(updateButton, cellParams());

            Button toggleButton = new Button(this);
            toggleButton.setAllCaps(false);
            toggleButton.setText(status == 1 ? "Deactivate" : "Activate");
            toggleButton.setTextColor(Color.parseColor(status == 1 ? "#D92D20" : "#12B76A"));
            if (isSelf) {
                toggleButton.setEnabled(false);
                toggleButton.setAlpha(0.4f);
            }
            toggleButton.setOnClickListener(view -> {
                db.setStatus(id, status == 1 ? 0 : 1);
                loadUsers();
            });
            row.addView(toggleButton, cellParams());

            usersTable.addView(row);
        }
        cursor.close();
    }

    private void openLink(String url) {
        if (url.isEmpty()) {
            Toast.makeText(this, "No link added", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }

        Uri uri = Uri.parse(url);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(uri);
        startActivity(intent);
    }

    private void showUpdateDialog(int id, String fullName, String email,
                                  String portfolio, String github) {
        int pad = dp(20);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, 0);

        EditText nameInput = input("Full name", fullName);
        EditText emailInput = input("Email address", email);
        EditText portfolioInput = input("Portfolio link", portfolio);
        EditText githubInput = input("GitHub link", github);

        layout.addView(nameInput);
        layout.addView(emailInput);
        layout.addView(portfolioInput);
        layout.addView(githubInput);

        new AlertDialog.Builder(this)
                .setTitle("Update account")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = nameInput.getText().toString().trim();
                    String newEmail = emailInput.getText().toString().trim();
                    String newPortfolio = portfolioInput.getText().toString().trim();
                    String newGithub = githubInput.getText().toString().trim();

                    if (newName.isEmpty()) {
                        Toast.makeText(this, "Full name is required", Toast.LENGTH_SHORT).show();
                    } else if (!Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                        Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
                    } else if (!newPortfolio.isEmpty()
                            && !Patterns.WEB_URL.matcher(newPortfolio).matches()) {
                        Toast.makeText(this, "Enter a valid portfolio link", Toast.LENGTH_SHORT).show();
                    } else if (!newGithub.isEmpty()
                            && !Patterns.WEB_URL.matcher(newGithub).matches()) {
                        Toast.makeText(this, "Enter a valid GitHub link", Toast.LENGTH_SHORT).show();
                    } else if (db.updateUser(id, newName, newEmail, newPortfolio, newGithub)) {
                        Toast.makeText(this, "Account updated", Toast.LENGTH_SHORT).show();
                        loadUsers();
                    } else {
                        Toast.makeText(this, "Email already used", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private EditText input(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        return e;
    }

    private TextView cell(String text, boolean header) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setPadding(dp(12), dp(10), dp(12), dp(10));
        t.setTextColor(header ? Color.WHITE : Color.parseColor("#172033"));
        t.setBackgroundColor(header ? Color.parseColor("#2457D6") : Color.WHITE);
        if (header) {
            t.setTypeface(null, Typeface.BOLD);
        }
        return t;
    }

    private TextView linkCell(String url) {
        TextView t = cell(url.isEmpty() ? "-" : url, false);
        if (!url.isEmpty()) {
            t.setTextColor(Color.parseColor("#2457D6"));
            t.setPaintFlags(t.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
            t.setOnClickListener(view -> openLink(url));
        }
        return t;
    }

    private ImageView photoCell(String path) {
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackgroundColor(Color.WHITE);
        ImageHelper.load(image, path);
        return image;
    }

    private TableRow.LayoutParams photoParams() {
        TableRow.LayoutParams p = new TableRow.LayoutParams(dp(56), dp(56));
        p.setMargins(1, 1, 1, 1);
        return p;
    }

    private TableRow.LayoutParams cellParams() {
        TableRow.LayoutParams p = new TableRow.LayoutParams(
                TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.MATCH_PARENT);
        p.setMargins(1, 1, 1, 1);
        return p;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void logout() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}