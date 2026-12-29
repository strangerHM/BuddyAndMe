
package com.example.buddyandme;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesManager {

    private static final String PREF_NAME = "BuddyAndMePreferences";

    private final SharedPreferences preferences;

    public PreferencesManager(Context context) {

        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // Save preferred place
    public void saveLastPlace(String place) {

        preferences.edit()
                .putString("last_place", place)
                .apply();
    }

    // Retrieve preferred place
    public String getLastPlace() {

        return preferences.getString(
                "last_place",
                "Home"
        );
    }

    // Save notification preference
    public void saveNotificationsEnabled(boolean enabled) {

        preferences.edit()
                .putBoolean("notifications_enabled", enabled)
                .apply();
    }

    public boolean areNotificationsEnabled() {

        return preferences.getBoolean(
                "notifications_enabled",
                true
        );
    }
}
