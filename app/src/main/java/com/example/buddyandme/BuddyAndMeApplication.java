package com.example.buddyandme;

import android.app.Application;

import com.google.firebase.database.FirebaseDatabase;

public class BuddyAndMeApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Enable Firebase offline data persistence
        FirebaseDatabase.getInstance()
                .setPersistenceEnabled(true);
    }
}