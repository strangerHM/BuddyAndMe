
package com.example.buddyandme;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "BuddyAndMe.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_PLACES = "saved_places";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "place_name";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_PLACES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT UNIQUE)";

        db.execSQL(query);

        // Insert default places only when database is first created
        String[] places = {
                "Home", "Office", "Mom's House",
                "Gym", "University"
        };

        for (String place : places) {
            ContentValues values = new ContentValues();
            values.put(COL_NAME, place);
            db.insert(TABLE_PLACES, null, values);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLACES);
        onCreate(db);
    }

    // CREATE
    public boolean addPlace(String name) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);

        return db.insert(TABLE_PLACES, null, values) != -1;
    }

    // READ
    public ArrayList<String> getAllPlaces() {

        ArrayList<String> places = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COL_NAME + " FROM " + TABLE_PLACES,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                places.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return places;
    }

    // UPDATE
    public boolean updatePlace(String oldName, String newName) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_NAME, newName);

        return db.update(
                TABLE_PLACES,
                values,
                COL_NAME + "=?",
                new String[]{oldName}
        ) > 0;
    }

    // DELETE
    public boolean deletePlace(String name) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_PLACES,
                COL_NAME + "=?",
                new String[]{name}
        ) > 0;
    }

    public void replaceAllPlaces(ArrayList<String> places) {

        SQLiteDatabase db = this.getWritableDatabase();

        db.beginTransaction();

        try {
            db.delete("saved_places", null, null);

            for (String place : places) {
                ContentValues values = new ContentValues();
                values.put("place_name", place);

                db.insert("saved_places", null, values);
            }

            db.setTransactionSuccessful();

        } finally {
            db.endTransaction();
        }
    }
}
