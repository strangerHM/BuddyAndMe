package com.example.buddyandme;

public class DashboardModule {
    private final String title;
    private final int iconResId;

    public DashboardModule(String title, int iconResId) {
        this.title = title;
        this.iconResId = iconResId;
    }

    public String getTitle() { return title; }
    public int getIconResId() { return iconResId; }
}


