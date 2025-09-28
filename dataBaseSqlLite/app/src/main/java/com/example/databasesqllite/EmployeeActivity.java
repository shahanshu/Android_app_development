package com.example.databasesqllite; // Use your actual package name

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment; // Import Fragment
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

// Implement the interface defined in ViewEmployeesFragment
public class EmployeeActivity extends AppCompatActivity implements EditEmployeeRequestListener {

    private static final String TAG = "EmployeeActivity"; // Log tag

    TabLayout tabLayout;
    ViewPager2 viewPager;
    ViewPagerAdapter viewPagerAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee);

        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);

        viewPagerAdapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(viewPagerAdapter);

        // Link TabLayout and ViewPager2 using TabLayoutMediator
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    // Set the text for each tab based on its position
                    switch (position) {
                        case 0:
                            tab.setText("Add/Edit"); // Updated tab title
                            break;
                        case 1:
                            tab.setText("View Employees");
                            break;
                    }
                }).attach(); // Don't forget to call attach()!

        // Optional: Set a title for this activity's ActionBar/Toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Employee Management");
        }
    }

    // --- Implementation of EditEmployeeRequestListener ---
    @Override
    public void onEditRequested(Employee employeeToEdit) {
        Log.d(TAG, "Edit requested in Activity for employee ID: " + employeeToEdit.getId());

        // 1. Switch ViewPager to the "Add/Edit" tab (index 0)
        viewPager.setCurrentItem(0, true); // true for smooth scroll

        // 2. Find the AddEmployeeFragment instance and pass data
        // Use post to ensure the fragment transaction has likely completed
        viewPager.post(() -> {
            // Attempt to find the fragment using the default tag format "f" + index
            Fragment currentFragment = getSupportFragmentManager()
                    .findFragmentByTag("f" + viewPager.getCurrentItem()); // Should be "f0"

            if (currentFragment instanceof AddEmployeeFragment) {
                Log.d(TAG, "Found AddEmployeeFragment instance. Calling prepareForUpdate.");
                // Cast and call the method to prepare the fragment for editing
                ((AddEmployeeFragment) currentFragment).prepareForUpdate(employeeToEdit);
            } else {
                // Log an error if the fragment couldn't be found or wasn't the correct type
                Log.e(TAG, "Could not find AddEmployeeFragment instance at index 0 to pass data. Found: " + currentFragment);
                Toast.makeText(this, "Error switching to edit mode", Toast.LENGTH_SHORT).show();
                // Fallback removed as viewPagerAdapter.getFragment(0) does not exist
            }
        });
    }
    // --- End of Implementation ---
}