package com.example.myapp;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class SharedPrefActivity extends Activity {

    private EditText prefName;
    private EditText prefPortfolio;
    private TextView prefSaved;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shared_pref);

        prefs = getSharedPreferences("profile_prefs", MODE_PRIVATE);

        prefName = findViewById(R.id.prefName);
        prefPortfolio = findViewById(R.id.prefPortfolio);
        prefSaved = findViewById(R.id.prefSaved);
        Button saveButton = findViewById(R.id.prefSaveButton);
        TextView back = findViewById(R.id.prefBack);

        prefName.setText(prefs.getString("name", ""));
        prefPortfolio.setText(prefs.getString("portfolio", ""));
        showSaved();

        saveButton.setOnClickListener(view -> save());
        back.setOnClickListener(view -> finish());
    }

    private void save() {
        String name = prefName.getText().toString().trim();
        String portfolio = prefPortfolio.getText().toString().trim();

        if (name.isEmpty()) {
            prefName.setError("Name is required");
            prefName.requestFocus();
            return;
        }

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("name", name);
        editor.putString("portfolio", portfolio);
        editor.apply();

        Toast.makeText(this, "Saved in SharedPreferences", Toast.LENGTH_SHORT).show();
        showSaved();
    }

    private void showSaved() {
        String name = prefs.getString("name", "");
        String portfolio = prefs.getString("portfolio", "");
        if (name.isEmpty()) {
            prefSaved.setText("Nothing saved yet");
        } else {
            prefSaved.setText("Saved name: " + name + "\nSaved portfolio: " + portfolio);
        }
    }
}