package com.example.databasesqllite; // Use your actual package name

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity; // Use FragmentActivity for constructor
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ViewPagerAdapter extends FragmentStateAdapter {

    // Number of tabs
    private static final int NUM_TABS = 2;

    // Constructor
    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    // Returns the fragment to display for a given position (tab)
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                // Position 0 corresponds to the first tab ("Add")
                return new AddEmployeeFragment();
            case 1:
                // Position 1 corresponds to the second tab ("View")
                return new ViewEmployeesFragment();
            default:
                // Should not happen with NUM_TABS = 2, but return a default
                return new AddEmployeeFragment(); // Or throw an exception
        }
    }

    // Returns the total number of tabs
    @Override
    public int getItemCount() {
        return NUM_TABS;
    }
}