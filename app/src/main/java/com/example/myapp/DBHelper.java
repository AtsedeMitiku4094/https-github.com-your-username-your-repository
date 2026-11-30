package com.example.myapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public DBHelper(Context context) {
        super(context, "MyApp.db", null, 5);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT, " +
                "email TEXT UNIQUE, " +
                "username TEXT UNIQUE, " +
                "portfolio TEXT DEFAULT '', " +
                "github TEXT DEFAULT '', " +
                "photo TEXT DEFAULT '', " +
                "password TEXT, " +
                "status INTEGER DEFAULT 1)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL("DROP TABLE IF EXISTS users");
            onCreate(db);
            return;
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE users ADD COLUMN portfolio TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE users ADD COLUMN github TEXT DEFAULT ''");
        }
        if (oldVersion < 5) {
            db.execSQL("ALTER TABLE users ADD COLUMN photo TEXT DEFAULT ''");
        }
    }

    public boolean registerUser(String fullName, String email, String username,
                                String portfolio, String github, String photo, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("full_name", fullName);
        values.put("email", email);
        values.put("username", username);
        values.put("portfolio", portfolio);
        values.put("github", github);
        values.put("photo", photo);
        values.put("password", password);
        values.put("status", 1);
        return db.insert("users", null, values) != -1;
    }

    public boolean userExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE username = ?",
                new String[]{username});
        boolean found = cursor.getCount() > 0;
        cursor.close();
        return found;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE username = ? AND password = ?",
                new String[]{username, password});
        boolean found = cursor.getCount() > 0;
        cursor.close();
        return found;
    }

    public boolean isActive(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT status FROM users WHERE username = ?",
                new String[]{username});
        boolean active = false;
        if (cursor.moveToFirst()) {
            active = cursor.getInt(0) == 1;
        }
        cursor.close();
        return active;
    }

    public Cursor getAllUsers() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT id, full_name, email, username, portfolio, github, photo, status " +
                        "FROM users ORDER BY id",
                null);
    }

    public void setStatus(int id, int status) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", status);
        db.update("users", values, "id = ?", new String[]{String.valueOf(id)});
    }

    public boolean updateUser(int id, String fullName, String email,
                              String portfolio, String github) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("full_name", fullName);
        values.put("email", email);
        values.put("portfolio", portfolio);
        values.put("github", github);
        int rows = db.updateWithOnConflict("users", values, "id = ?",
                new String[]{String.valueOf(id)}, SQLiteDatabase.CONFLICT_IGNORE);
        return rows > 0;
    }
}