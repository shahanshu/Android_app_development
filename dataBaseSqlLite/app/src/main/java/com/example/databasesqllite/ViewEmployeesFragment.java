package com.example.databasesqllite; // Use your actual package name

import android.content.Context; // Needed for onAttach
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast; // For showing feedback

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog; // For confirmation dialog
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

// Interface definition for Edit request callback
interface EditEmployeeRequestListener {
    void onEditRequested(Employee employeeToEdit);
}

// Implement the listener interface defined in the adapter
public class ViewEmployeesFragment extends Fragment implements EmployeeAdapter.OnItemInteractionListener {

    private static final String TAG = "ViewEmployeesFragment";

    // Declare layout views and helpers
    private RecyclerView rvEmployees;
    private TextView tvEmptyView;
    private DatabaseHelper databaseHelper;
    private EmployeeAdapter employeeAdapter;
    private List<Employee> employeeList; // Keep a reference to the list

    // Listener for edit requests
    private EditEmployeeRequestListener editListener;

    // Required empty public constructor
    public ViewEmployeesFragment() {
    }

    // Called when the fragment attaches to the activity
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // Ensure the hosting activity implements the callback interface
        if (context instanceof EditEmployeeRequestListener) {
            editListener = (EditEmployeeRequestListener) context;
        } else {
            // Throw runtime exception if activity doesn't implement listener
            throw new RuntimeException(context.toString()
                    + " must implement EditEmployeeRequestListener");
        }
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_view_employees, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(getActivity());

        // Initialize the list
        employeeList = new ArrayList<>();

        // Find views by their IDs
        rvEmployees = view.findViewById(R.id.rvEmployees);
        tvEmptyView = view.findViewById(R.id.tvEmptyView);

        // Setup RecyclerView
        rvEmployees.setLayoutManager(new LinearLayoutManager(getActivity()));

        // Create adapter instance, passing 'this' as the listener for item interactions
        employeeAdapter = new EmployeeAdapter(getActivity(), employeeList, this);

        // Set adapter to RecyclerView
        rvEmployees.setAdapter(employeeAdapter);

        // Load initial data when the view is first created
        loadEmployees();
    }

    // Method to load employees from the database
    private void loadEmployees() {
        Log.d(TAG, "Loading employees from database...");
        if (databaseHelper != null && employeeAdapter != null) {
            // Fetch the latest data from the database
            List<Employee> updatedList = databaseHelper.getAllEmployees();

            // Update the adapter's data
            employeeAdapter.updateData(updatedList);

            // Update our local list reference as well
            employeeList.clear();
            employeeList.addAll(updatedList);

            // Check if the list is empty to show/hide the message
            checkEmptyView();
            Log.d(TAG, "Employee list updated. Count: " + employeeAdapter.getItemCount());
        } else {
            Log.e(TAG, "DatabaseHelper or EmployeeAdapter is null, cannot load employees.");
        }
    }

    // Method to check if the list is empty and show/hide the empty view text
    private void checkEmptyView() {
        if (employeeAdapter != null) {
            if (employeeAdapter.getItemCount() == 0) {
                Log.d(TAG, "Employee list is empty. Showing empty view.");
                rvEmployees.setVisibility(View.GONE); // Hide RecyclerView
                tvEmptyView.setVisibility(View.VISIBLE); // Show "No employees" text
            } else {
                Log.d(TAG, "Employee list has items. Showing RecyclerView.");
                rvEmployees.setVisibility(View.VISIBLE); // Show RecyclerView
                tvEmptyView.setVisibility(View.GONE); // Hide "No employees" text
            }
        }
    }

    // Refresh data when the fragment becomes visible/resumed
    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called. Refreshing employee list.");
        // Load/refresh the employee list every time the fragment is resumed
        loadEmployees();
    }

    // --- Implementation of EmployeeAdapter.OnItemInteractionListener ---

    @Override
    public void onDeleteClick(int position) {
        // Get the employee object to be deleted
        Employee employeeToDelete = employeeAdapter.getEmployeeAt(position);

        if (employeeToDelete == null) {
            Log.e(TAG, "Could not get employee at position: " + position);
            Toast.makeText(getActivity(), "Error finding employee", Toast.LENGTH_SHORT).show();
            return;
        }

        final long employeeId = employeeToDelete.getId();
        final String employeeName = employeeToDelete.getName();

        Log.d(TAG, "Attempting to delete employee ID: " + employeeId + ", Name: " + employeeName);

        // Show confirmation dialog before deleting
        new AlertDialog.Builder(requireActivity()) // Use requireActivity() for non-null context
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete employee '" + employeeName + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // User confirmed deletion
                    performDelete(employeeId, employeeName);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    // User cancelled, do nothing
                    dialog.dismiss();
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    // Helper method to perform the actual deletion after confirmation
    private void performDelete(long employeeId, String employeeName) {
        // Call database helper to delete
        int rowsAffected = databaseHelper.deleteEmployee(employeeId);

        // Check result and provide feedback
        if (rowsAffected > 0) {
            Log.i(TAG, "Successfully deleted employee ID: " + employeeId);
            Toast.makeText(getActivity(), "Employee '" + employeeName + "' deleted", Toast.LENGTH_SHORT).show();
            // Refresh the list in the RecyclerView
            loadEmployees();
        } else {
            Log.e(TAG, "Error deleting employee ID: " + employeeId + ". Rows affected: " + rowsAffected);
            Toast.makeText(getActivity(), "Error deleting employee", Toast.LENGTH_SHORT).show();
        }
    }

    // Implement the onEditClick method from the listener interface
    @Override
    public void onEditClick(int position) {
        Employee employeeToEdit = employeeAdapter.getEmployeeAt(position);
        // Check if employee data and listener are valid
        if (employeeToEdit != null && editListener != null) {
            Log.d(TAG, "Edit requested for employee ID: " + employeeToEdit.getId());
            // Notify the hosting Activity via the interface
            editListener.onEditRequested(employeeToEdit);
        } else {
            Log.e(TAG, "Could not get employee or listener for edit at position: " + position);
            Toast.makeText(getActivity(), "Error preparing edit", Toast.LENGTH_SHORT).show();
        }
    }

    // Called when the fragment detaches from the activity
    @Override
    public void onDetach() {
        super.onDetach();
        editListener = null; // Release the listener reference to avoid memory leaks
    }
}