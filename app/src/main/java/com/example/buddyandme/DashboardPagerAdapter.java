package com.example.buddyandme;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class DashboardPagerAdapter extends FragmentStateAdapter {

    private final String userName, userEmail;

    public DashboardPagerAdapter(@NonNull FragmentActivity activity, String userName, String userEmail) {
        super(activity);
        this.userName = userName;
        this.userEmail = userEmail;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            return ModulesFragment.newInstance(userName, userEmail);
        } else {
            return new SavedPlacesFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}