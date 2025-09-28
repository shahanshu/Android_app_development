package com.example.multi_screening;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // Declare view variables
    EditText editTextName;
    Button buttonGoToSecond;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- Boilerplate EdgeToEdge setup (keep as is) ---
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // --- End Boilerplate ---

        // Find views by their IDs from the layout
        editTextName = findViewById(R.id.editTextName);
        buttonGoToSecond = findViewById(R.id.buttonGoToSecond);

        // Set a click listener on the button
        buttonGoToSecond.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 1. Get text from EditText
                String inputText = editTextName.getText().toString().trim(); // .trim() removes leading/trailing spaces

                // Optional: Check if input is empty
                if (inputText.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter some text!", Toast.LENGTH_SHORT).show();
                    return; // Stop further execution if empty
                }

                // 2. Show a Toast message with the input text
                Toast.makeText(MainActivity.this, "Hello: " + inputText, Toast.LENGTH_SHORT).show();

                // 3. Create an Intent to start MainActivity2
                Intent intent = new Intent(MainActivity.this, MainActivity2.class);

                // 4. Start the second activity
                startActivity(intent);
            }
        });
    }
}