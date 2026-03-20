package com.wilerhub.x;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PinActivity extends AppCompatActivity {
    // In a real app, don't hardcode this! Use EncryptedSharedPreferences.
    private static final String STATIC_PIN = "1556";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin);

        EditText pinInput = findViewById(R.id.pinInput);
        Button btnUnlock = findViewById(R.id.btnUnlock);

        btnUnlock.setOnClickListener(v -> {
            String enteredPin = pinInput.getText().toString();

            if (enteredPin.equals(STATIC_PIN)) {
                // Success! Move to Main
                Intent intent = new Intent(PinActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Destroys PinActivity so back button doesn't return here
            } else {
                Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                pinInput.setText("");
            }
        });
    }
}