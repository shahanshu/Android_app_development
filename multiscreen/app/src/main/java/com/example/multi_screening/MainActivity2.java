package com.example.multi_screening;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// No changes needed from your original code for this simple case
public class MainActivity2 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- Boilerplate EdgeToEdge setup (keep as is) ---
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2); // Loads the layout we defined
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // --- End Boilerplate ---

        // No additional logic needed here for this example.
        // We just need to show the layout defined in activity_main2.xml.
    }
}