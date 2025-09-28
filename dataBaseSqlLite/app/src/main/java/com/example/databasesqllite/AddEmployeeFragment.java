package com.example.databasesqllite;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Locale; // For formatting salary string

public class AddEmployeeFragment extends Fragment {

    private static final String TAG = "AddEmployeeFragment";

    private TextInputLayout tilEmployeeName, tilEmployeeSerial, tilEmployeeSalary;
    private TextInputEditText etEmployeeName, etEmployeeSerial, etEmployeeSalary;
    private Button btnAddOrUpdateEmployee; // Renamed button variable

    private DatabaseHelper databaseHelper;

    // Fields to manage edit state
    private boolean isEditing = false;
    private Employee employeeToEdit = null;

    public AddEmployeeFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_employee, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        databaseHelper = new DatabaseHelper(getActivity());

        tilEmployeeName = view.findViewById(R.id.tilEmployeeName);
        etEmployeeName = view.findViewById(R.id.etEmployeeName);
        tilEmployeeSerial = view.findViewById(R.id.tilEmployeeSerial);
        etEmployeeSerial = view.findViewById(R.id.etEmployeeSerial);
        tilEmployeeSalary = view.findViewById(R.id.tilEmployeeSalary);
        etEmployeeSalary = view.findViewById(R.id.etEmployeeSalary);
        // Find button by its ID (ensure ID is btnAddEmployee in XML or update here)
        btnAddOrUpdateEmployee = view.findViewById(R.id.btnAddEmployee);

        // Set initial state (Add mode)
        setupAddMode();

        // Set OnClickListener for the Add/Update Button
        btnAddOrUpdateEmployee.setOnClickListener(v -> {
            addOrUpdateEmployee(); // Call combined method
        });

        // Check if we were launched in edit mode (data might have been set via prepareForUpdate)
        // This check might be redundant if prepareForUpdate always happens after view creation
        // but doesn't hurt.
        if (isEditing && employeeToEdit != null) {
            populateFieldsForEdit();
        }
    }

    // Public method called by Activity to set up edit mode
    public void prepareForUpdate(Employee employee) {
        Log.d(TAG, "prepareForUpdate called for employee ID: " + employee.getId());
        employeeToEdit = employee;
        isEditing = true;

        // If view is already created, update UI immediately
        if (btnAddOrUpdateEmployee != null) {
            populateFieldsForEdit();
        } else {
            // View not created yet, onViewCreated will handle population
            Log.d(TAG, "View not ready in prepareForUpdate, will populate in onViewCreated");
        }
    }

    // Helper to populate fields when editing
    private void populateFieldsForEdit() {
        if (employeeToEdit == null) return;

        etEmployeeName.setText(employeeToEdit.getName());
        etEmployeeSerial.setText(employeeToEdit.getSerial());
        // Format salary for EditText (avoid scientific notation for large numbers)
        etEmployeeSalary.setText(String.format(Locale.US, "%.2f", employeeToEdit.getSalary()));
        btnAddOrUpdateEmployee.setText("Update Employee");
        Log.d(TAG, "Fields populated for editing employee ID: " + employeeToEdit.getId());

        // Optional: Set title or indicator that we are editing
        // ((AppCompatActivity)getActivity()).getSupportActionBar().setSubtitle("Editing: " + employeeToEdit.getName());
    }

    // Helper to reset fields and button for Add mode
    private void setupAddMode() {
        isEditing = false;
        employeeToEdit = null;

        // Check if views are available before accessing them
        if (etEmployeeName != null) etEmployeeName.setText("");
        if (etEmployeeSerial != null) etEmployeeSerial.setText("");
        if (etEmployeeSalary != null) etEmployeeSalary.setText("");
        if (btnAddOrUpdateEmployee != null) btnAddOrUpdateEmployee.setText("Add Employee");

        // Clear errors if views exist
        if (tilEmployeeName != null) tilEmployeeName.setError(null);
        if (tilEmployeeSerial != null) tilEmployeeSerial.setError(null);
        if (tilEmployeeSalary != null) tilEmployeeSalary.setError(null);

        // Optional: Clear subtitle if set during edit
        // if (getActivity() instanceof AppCompatActivity) {
        //    ((AppCompatActivity)getActivity()).getSupportActionBar().setSubtitle(null);
        // }
        Log.d(TAG, "Fragment reset to Add mode.");
    }


    // Combined method to handle both Add and Update logic
    private void addOrUpdateEmployee() {
        // Clear previous errors
        tilEmployeeName.setError(null);
        tilEmployeeSerial.setError(null);
        tilEmployeeSalary.setError(null);

        // Get text
        String name = etEmployeeName.getText().toString().trim();
        String serial = etEmployeeSerial.getText().toString().trim();
        String salaryStr = etEmployeeSalary.getText().toString().trim();

        // Validation
        boolean isValid = true;
        if (TextUtils.isEmpty(name)) {
            tilEmployeeName.setError("Employee name is required");
            isValid = false;
        }
        if (TextUtils.isEmpty(salaryStr)) {
            tilEmployeeSalary.setError("Salary is required");
            isValid = false;
        }
        if (!isValid) return;

        // Parse Salary
        double salary = 0.0;
        try {
            salary = Double.parseDouble(salaryStr);
            if (salary < 0) {
                tilEmployeeSalary.setError("Salary cannot be negative");
                return;
            }
        } catch (NumberFormatException e) {
            tilEmployeeSalary.setError("Invalid salary format");
            return;
        }

        // --- Decide Add or Update ---
        if (isEditing && employeeToEdit != null) {
            // --- UPDATE ---
            Log.d(TAG, "Attempting to update employee ID: " + employeeToEdit.getId());
            Employee updatedEmployee = new Employee(employeeToEdit.getId(), name, serial, salary);
            int rowsAffected = databaseHelper.updateEmployee(updatedEmployee);

            if (rowsAffected > 0) {
                Toast.makeText(getActivity(), "Employee Updated Successfully", Toast.LENGTH_SHORT).show();
                Log.i(TAG, "Employee updated successfully.");
                // Reset to Add mode after successful update
                setupAddMode();
                // Optional: Switch back to View tab
                // if (getActivity() instanceof EmployeeActivity) {
                //     ((EmployeeActivity) getActivity()).viewPager.setCurrentItem(1);
                // }
            } else {
                Toast.makeText(getActivity(), "Error Updating Employee", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error updating employee in database.");
            }

        } else {
            // --- ADD ---
            Log.d(TAG, "Attempting to add new employee.");
            Employee newEmployee = new Employee(name, serial, salary);
            long resultId = databaseHelper.addEmployee(newEmployee);

            if (resultId > -1) {
                Toast.makeText(getActivity(), "Employee Added Successfully (ID: " + resultId + ")", Toast.LENGTH_SHORT).show();
                Log.i(TAG, "Employee added successfully with ID: " + resultId);
                // Clear fields for next entry (already part of setupAddMode)
                setupAddMode(); // Reset fields and ensure button text is correct
                etEmployeeName.requestFocus();
            } else {
                Toast.makeText(getActivity(), "Error Adding Employee", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error adding employee to database.");
            }
        }
    }

    // Reset to add mode if fragment is paused/stopped unexpectedly while editing
    @Override
    public void onPause() {
        super.onPause();
        // If user navigates away while editing, reset the form next time it's shown
        // This prevents accidental updates if they come back later.
        // Consider if this is the desired behavior - maybe save state instead?
        // For simplicity, we reset.
        if (isEditing) {
            Log.d(TAG, "onPause called while editing, resetting to Add mode for next time.");
            // Don't clear fields here, just reset the state flags
            // The fields will be cleared by setupAddMode when view is created again
            // or when user explicitly clears/saves. Let's just reset the state.
            // setupAddMode(); // Re-evaluate if resetting fields here is best UX
            isEditing = false;
            employeeToEdit = null;
            // Ensure button text resets if view is still alive
            if(btnAddOrUpdateEmployee != null) btnAddOrUpdateEmployee.setText("Add Employee");
        }
    }
}