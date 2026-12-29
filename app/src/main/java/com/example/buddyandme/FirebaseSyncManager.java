package com.example.buddyandme;

import android.util.Base64;
import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class FirebaseSyncManager {

    private static final String TAG = "FirebaseSync";

    private final DatabaseHelper databaseHelper;
    private final DatabaseReference placesReference;

    private ValueEventListener placesListener;

    public FirebaseSyncManager(DatabaseHelper databaseHelper) {

        this.databaseHelper = databaseHelper;

        // Demo account path in Firebase
        placesReference = FirebaseDatabase.getInstance()
                .getReference("savedPlaces")
                .child("demoUser");
    }

    // Start listening for cloud changes
    public void startSync() {

        placesReference.keepSynced(true);

        if (placesListener != null) {
            return;
        }

        placesListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                ArrayList<String> remotePlaces = new ArrayList<>();

                if (snapshot.exists()) {

                    for (DataSnapshot child : snapshot.getChildren()) {

                        String place = child.getValue(String.class);

                        if (place != null) {
                            remotePlaces.add(place);
                        }
                    }

                    // Update SQLite only if cloud data is different
                    ArrayList<String> localPlaces =
                            databaseHelper.getAllPlaces();

                    Collections.sort(remotePlaces);
                    Collections.sort(localPlaces);

                    if (!remotePlaces.equals(localPlaces)) {
                        databaseHelper.replaceAllPlaces(remotePlaces);
                        Log.d(TAG, "Places downloaded from Firebase");
                    }

                } else {

                    // First sync: upload existing SQLite data
                    ArrayList<String> localPlaces =
                            databaseHelper.getAllPlaces();

                    if (!localPlaces.isEmpty()) {
                        uploadLocalPlaces();
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Firebase sync failed: "
                        + error.getMessage());
            }
        };

        placesReference.addValueEventListener(placesListener);
    }

    // Upload SQLite data to Firebase
    public void uploadLocalPlaces() {

        ArrayList<String> localPlaces =
                databaseHelper.getAllPlaces();

        Map<String, String> cloudPlaces = new HashMap<>();

        for (String place : localPlaces) {

            String key = Base64.encodeToString(
                    place.getBytes(StandardCharsets.UTF_8),
                    Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING
            );

            cloudPlaces.put(key, place);
        }

        if (cloudPlaces.isEmpty()) {
            placesReference.setValue(null);
        } else {
            placesReference.setValue(cloudPlaces);
        }

        Log.d(TAG, "Local places uploaded to Firebase");
    }

    // Stop listening when the screen is destroyed
    public void stopSync() {

        if (placesListener != null) {
            placesReference.removeEventListener(placesListener);
            placesListener = null;
        }
    }
}