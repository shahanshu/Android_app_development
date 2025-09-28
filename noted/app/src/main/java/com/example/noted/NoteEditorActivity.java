package com.example.noted;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button; // Import Button
import android.widget.EditText; // Still use EditText for type, findViewById finds TextInputEditText
import android.widget.Toast; // Ensure Toast is imported

import androidx.activity.EdgeToEdge; // Keep import if needed, but call might be commented out
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashSet;
import java.util.Set;

public class NoteEditorActivity extends AppCompatActivity {

    // Key for passing the ID via Intent (remains the same)
    public static final String EXTRA_NOTE_ID = "com.example.noted.NOTE_ID";

    // Variable type is EditText, but it will hold the TextInputEditText found by ID
    private EditText editTextTask;
    private Button buttonSaveTask; // Variable for the Button
    private SharedPreferences sharedPreferences;
    private String currentTodoId;
    private boolean isNewTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Consider commenting out EdgeToEdge if using a standard theme/Toolbar setup
        // EdgeToEdge.enable(this);

        setContentView(R.layout.activity_note_editor); // Uses the layout with TextInputLayout

        // Find the TextInputEditText using its ID
        editTextTask = findViewById(R.id.editTextNote);
        // Find the Button using its ID
        buttonSaveTask = findViewById(R.id.buttonSaveTask);

        // Access SharedPreferences using constants from MainActivity
        sharedPreferences = getSharedPreferences(MainActivity.TODO_PREFS, Context.MODE_PRIVATE);

        // Check if editing or creating new
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_NOTE_ID)) {
            // Editing existing task
            currentTodoId = intent.getStringExtra(EXTRA_NOTE_ID);
            isNewTask = false;
            loadTaskText(); // Load the existing text
            // Optional: Change button text if desired for editing state
            // buttonSaveTask.setText("Update Task");
        } else {
            // Creating new task
            currentTodoId = null;
            isNewTask = true;
            // Button text defaults to "Save Task" from XML
        }

        // --- Set OnClickListener for the Save Button ---
        buttonSaveTask.setOnClickListener(v -> {
            // Try to save the task, check if successful
            if (saveTask()) {
                finish(); // Close the activity ONLY if save was successful
            }
        });

        // Apply window insets padding (adjust or remove if using standard Toolbar/theme)
        /*
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        */
    }

    /**
     * Loads the task text from SharedPreferences into the EditText.
     */
    private void loadTaskText() {
        if (currentTodoId != null && !isNewTask) {
            // Load text using the correct prefix
            String taskText = sharedPreferences.getString(MainActivity.TODO_TEXT_PREFIX + currentTodoId, "");
            editTextTask.setText(taskText);
            // Move cursor to the end
            if (taskText != null) {
                editTextTask.setSelection(taskText.length());
            }
        }
    }

    /**
     * Saves the current task text to SharedPreferences.
     * Handles new vs existing tasks and sets initial status for new tasks.
     * Returns true if the save operation was performed, false otherwise (e.g., empty new task).
     */
    private boolean saveTask() {
        String taskText = editTextTask.getText().toString().trim();

        // Prevent saving if it's a new task and the text is empty
        if (isNewTask && taskText.isEmpty()) {
            Toast.makeText(this, "Task description cannot be empty", Toast.LENGTH_SHORT).show();
            return false; // Indicate save was not successful
        }

        SharedPreferences.Editor editor = sharedPreferences.edit();
        String feedbackMessage; // For the confirmation Toast

        if (isNewTask) {
            // --- Saving a NEW task ---
            currentTodoId = String.valueOf(System.currentTimeMillis()); // Generate ID

            // Add ID to the set
            Set<String> todoIds = sharedPreferences.getStringSet(MainActivity.TODO_IDS_KEY, new HashSet<>());
            Set<String> newTodoIds = new HashSet<>(todoIds);
            newTodoIds.add(currentTodoId);
            editor.putStringSet(MainActivity.TODO_IDS_KEY, newTodoIds);

            // Save text
            editor.putString(MainActivity.TODO_TEXT_PREFIX + currentTodoId, taskText);

            // Save initial status (false = incomplete)
            editor.putBoolean(MainActivity.TODO_STATUS_PREFIX + currentTodoId, false);

            feedbackMessage = "Task added";
            isNewTask = false; // No longer a new task after first save

        } else {
            // --- Updating an EXISTING task ---
            // Only update the text; status is handled in MainActivity's adapter
            editor.putString(MainActivity.TODO_TEXT_PREFIX + currentTodoId, taskText);
            feedbackMessage = "Task updated";
        }

        // Apply changes to SharedPreferences
        editor.apply();

        // Show confirmation Toast
        Toast.makeText(this, feedbackMessage, Toast.LENGTH_SHORT).show();
        return true; // Indicate save was successful
    }


    /**
     * Called when the activity is paused.
     * Saving is NO LONGER done here automatically.
     */
    @Override
    protected void onPause() {
        super.onPause();
        // NO automatic saving here - user must press the button
    }

}