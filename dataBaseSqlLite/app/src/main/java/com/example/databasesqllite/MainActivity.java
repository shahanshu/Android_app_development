package com.example.databasesqllite; // Use your actual package name here

import android.content.Intent; // Import Intent class
import android.os.Bundle;
import android.view.View; // Import View class for OnClickListener
import android.widget.Button; // Import Button class

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // Declare the Button variable
    Button btnGoToEmployees;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main); // Sets the layout from activity_main.xml

        // Find the button by its ID from the layout
        btnGoToEmployees = findViewById(R.id.btnGoToEmployees);

        // Set up the click listener for the button
        btnGoToEmployees.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start EmployeeActivity
                // We specify the current context (this) and the target activity class
                Intent intent = new Intent(MainActivity.this, EmployeeActivity.class);

                // Start the EmployeeActivity
                startActivity(intent);
            }
        });


        // --- Existing EdgeToEdge code ---
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // --- End of EdgeToEdge code ---
    }
}