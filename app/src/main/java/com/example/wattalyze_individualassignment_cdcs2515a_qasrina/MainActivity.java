package com.example.wattalyze_individualassignment_cdcs2515a_qasrina;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    DataHelper dbHelper;

    EditText editTextMonth, editTextUnits;
    SeekBar seekBarRebate;

    TextView textViewRebate;
    TextView textViewTotalCharges;
    TextView textViewRebateAmount;
    TextView textViewFinalCost;

    Button buttonCalculate, buttonSaveHistory;

    String calculatedMonth;
    int calculatedUnits;
    double calculatedRebate;
    double calculatedTotalCharges;
    double calculatedFinalCost;

    boolean isCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this);

        editTextMonth = findViewById(R.id.editTextMonth);
        editTextUnits = findViewById(R.id.editTextUnits);

        seekBarRebate = findViewById(R.id.seekBarRebate);

        textViewRebate = findViewById(R.id.textViewRebate);
        textViewTotalCharges = findViewById(R.id.textViewTotalCharges);
        textViewRebateAmount = findViewById(R.id.textViewRebateAmount);
        textViewFinalCost = findViewById(R.id.textViewFinalCost);

        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSaveHistory = findViewById(R.id.buttonSaveHistory);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left + 20,
                    systemBars.top,
                    systemBars.right + 20,
                    systemBars.bottom
            );
            return insets;
        });

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textViewRebate.setText("REBATE: " + progress + "%");
                isCalculated = false;
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        buttonCalculate.setOnClickListener(v -> {
            calculateBill();
        });

        buttonSaveHistory.setOnClickListener(v -> {

            if (!calculateBill()) {
                return;
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();

            db.execSQL("INSERT INTO electricity_bill " +
                    "(month, units, totalCharges, rebate, finalCost) VALUES('" +
                    calculatedMonth + "', " +
                    calculatedUnits + ", " +
                    calculatedTotalCharges + ", " +
                    calculatedRebate + ", " +
                    calculatedFinalCost + ")");

            Toast.makeText(MainActivity.this,
                    "Bill record saved successfully",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }

    private boolean calculateBill() {

        String month = editTextMonth.getText().toString().trim();

        if (!month.isEmpty()) {
            month = month.substring(0, 1).toUpperCase()
                    + month.substring(1).toLowerCase();
        }

        String unitsInput = editTextUnits.getText().toString().trim();

        // Check empty inputs
        if (month.isEmpty() || unitsInput.isEmpty()) {
            Toast.makeText(this, "Please enter all information",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        // Check valid month
        if (!month.equals("January") &&
                !month.equals("February") &&
                !month.equals("March") &&
                !month.equals("April") &&
                !month.equals("May") &&
                !month.equals("June") &&
                !month.equals("July") &&
                !month.equals("August") &&
                !month.equals("September") &&
                !month.equals("October") &&
                !month.equals("November") &&
                !month.equals("December")) {

            Toast.makeText(this, "Please enter a valid month",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        int units = Integer.parseInt(unitsInput);

        // Check electricity usage range
        if (units < 1 || units > 1000) {
            Toast.makeText(this,
                    "Electricity usage must be between 1 and 1000 kWh",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        // Calculate total electricity charges
        double totalCharges;

        if (units <= 200) {
            totalCharges = units * 0.218;
        } else if (units <= 300) {
            totalCharges = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334)
                    + ((units - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218) + (100 * 0.334)
                    + (300 * 0.516) + ((units - 600) * 0.546);
        }

        // Calculate rebate
        double rebate = seekBarRebate.getProgress();
        double rebateAmount = totalCharges * rebate / 100;
        double finalCost = totalCharges - rebateAmount;

        // Store calculated values temporarily
        calculatedMonth = month;
        calculatedUnits = units;
        calculatedRebate = rebate;
        calculatedTotalCharges = totalCharges;
        calculatedFinalCost = finalCost;

        // Display calculation results
        textViewTotalCharges.setText(
                String.format(java.util.Locale.US, "RM %.2f", totalCharges));

        textViewRebateAmount.setText(
                String.format(java.util.Locale.US, "- RM %.2f", rebateAmount));

        textViewFinalCost.setText(
                String.format(java.util.Locale.US, "RM %.2f", finalCost));

        isCalculated = true;

        Toast.makeText(this, "Bill calculated successfully",
                Toast.LENGTH_SHORT).show();

        return true;
    }
}
