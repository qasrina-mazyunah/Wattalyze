package com.example.wattalyze_individualassignment_cdcs2515a_qasrina;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    Button buttonStartCalculation, buttonBillHistory, buttonAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        buttonStartCalculation = findViewById(R.id.buttonStartCalculation);
        buttonBillHistory = findViewById(R.id.buttonBillHistory);
        buttonAbout = findViewById(R.id.buttonAbout);

        // Start Calculation
        buttonStartCalculation.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MainActivity.class);
            startActivity(intent);
        });

        // Bill History
        buttonBillHistory.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        // About Me and Wattalyze
        buttonAbout.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }
}
