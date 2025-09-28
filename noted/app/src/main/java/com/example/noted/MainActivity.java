package com.example.noted;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
// import android.widget.Toast; // Uncomment if using Toast feedback in adapter

import androidx.activity.EdgeToEdge; // Keep import for now, but call might be removed
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar; // Import ActionBar
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Import Toolbar
import androidx.core.graphics.Insets; // Keep import for now
import androidx.core.view.ViewCompat; // Keep import for now
import androidx.core.view.WindowInsetsCompat; // Keep import for now
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private RecyclerView todosRecyclerView;
    private FloatingActionButton fabAddTask;
    private TodoAdapter todoAdapter;
    private ArrayList<String> todoIds;
    private SharedPreferences sharedPreferences;
    private Toolbar toolbarMain; // Variable for the Toolbar

    public static final String TODO_PREFS = "TodoPrefs";
    public static final String TODO_IDS_KEY = "TodoIDs";
    public static final String TODO_TEXT_PREFIX = "todo_text_";
    public static final String TODO_STATUS_PREFIX = "todo_status_";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Consider removing or commenting out EdgeToEdge if it conflicts with Toolbar
        // EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        // --- Setup Toolbar ---
        toolbarMain = findViewById(R.id.toolbarMain); // Find the toolbar from layout
        setSupportActionBar(toolbarMain); // Set the Toolbar as the ActionBar
        // --- End Toolbar Setup ---

        // --- Set ActionBar Title ---
        // Now that setSupportActionBar is called, getSupportActionBar should work
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("Siddharth Bro !!!"); // Set the desired title
        }
        // --- End ActionBar Title ---0

        sharedPreferences = getSharedPreferences(TODO_PREFS, Context.MODE_PRIVATE);

        todosRecyclerView = findViewById(R.id.notesRecyclerView);
        fabAddTask = findViewById(R.id.fabAddNote);

        todoIds = new ArrayList<>();

        setupRecyclerView(); // Includes divider setup

        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NoteEditorActivity.class);
            startActivity(intent);
        });

        // Consider removing or commenting out the WindowInsets listener if using standard Toolbar
        /*
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Applying padding might conflict with Toolbar layout
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        */
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTodos();
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        todosRecyclerView.setLayoutManager(layoutManager);

        todoAdapter = new TodoAdapter(this, todoIds, sharedPreferences);
        todosRecyclerView.setAdapter(todoAdapter);

        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(
                todosRecyclerView.getContext(),
                layoutManager.getOrientation()
        );
        todosRecyclerView.addItemDecoration(dividerItemDecoration);
    }

    private void loadTodos() {
        Set<String> savedTodoIds = sharedPreferences.getStringSet(TODO_IDS_KEY, new HashSet<>());
        todoIds.clear();
        todoIds.addAll(savedTodoIds);
        try {
            Collections.sort(todoIds, (id1, id2) -> Long.compare(Long.parseLong(id2), Long.parseLong(id1)));
        } catch (NumberFormatException e) {
            Collections.sort(todoIds, Collections.reverseOrder());
        }
        if (todoAdapter != null) {
            todoAdapter.notifyDataSetChanged();
        }
    }

    // --- TodoAdapter Inner Class (No changes needed here) ---
    public static class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {

        private final Context context;
        private final ArrayList<String> todoIds;
        private final SharedPreferences sharedPreferences;

        public TodoAdapter(Context context, ArrayList<String> todoIds, SharedPreferences sharedPreferences) {
            this.context = context;
            this.todoIds = todoIds;
            this.sharedPreferences = sharedPreferences;
        }

        @NonNull
        @Override
        public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.list_item_note, parent, false);
            return new TodoViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
            String todoId = todoIds.get(position);
            String taskText = sharedPreferences.getString(MainActivity.TODO_TEXT_PREFIX + todoId, "");
            boolean isCompleted = sharedPreferences.getBoolean(MainActivity.TODO_STATUS_PREFIX + todoId, false);

            holder.taskTextView.setText(taskText);

            holder.taskCheckBox.setOnCheckedChangeListener(null);
            holder.taskCheckBox.setChecked(isCompleted);
            applyStrikeThrough(holder.taskTextView, isCompleted);

            holder.taskCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean(MainActivity.TODO_STATUS_PREFIX + todoId, isChecked);
                editor.apply();
                applyStrikeThrough(holder.taskTextView, isChecked);
            });

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, NoteEditorActivity.class);
                intent.putExtra(NoteEditorActivity.EXTRA_NOTE_ID, todoId);
                context.startActivity(intent);
            });
        }

        private void applyStrikeThrough(TextView textView, boolean apply) {
            if (apply) {
                textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                textView.setAlpha(0.5f);
            } else {
                textView.setPaintFlags(textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                textView.setAlpha(1.0f);
            }
        }

        @Override
        public int getItemCount() {
            return todoIds.size();
        }

        public static class TodoViewHolder extends RecyclerView.ViewHolder {
            CheckBox taskCheckBox;
            TextView taskTextView;

            public TodoViewHolder(@NonNull View itemView) {
                super(itemView);
                taskCheckBox = itemView.findViewById(R.id.checkBoxTodo);
                taskTextView = itemView.findViewById(R.id.textViewNote);
            }
        }
    }
}