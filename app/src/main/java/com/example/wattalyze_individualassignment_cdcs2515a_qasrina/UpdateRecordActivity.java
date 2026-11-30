package com.example.wattalyze_individualassignment_cdcs2515a_qasrina;

import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class UpdateRecordActivity extends AppCompatActivity {

    DataHelper dbHelper;

    EditText editTextMonth, editTextUnits, editTextRebate;
    Button buttonUpdate, buttonBack;

    int recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_record);

        dbHelper = new DataHelper(this);

        editTextMonth = findViewById(R.id.editTextMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        editTextRebate = findViewById(R.id.editTextRebate);

        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonBack = findViewById(R.id.buttonBack);

        // Adjust screen spacing
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(
                    systemBars.left + 16,
                    systemBars.top + 16,
                    systemBars.right + 16,
                    systemBars.bottom + 16
            );

            return insets;
        });

        // Get selected record ID
        recordId = getIntent().getIntExtra("recordId", -1);

        // Retrieve existing bill record
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM electricity_bill WHERE id = ?",
                new String[]{String.valueOf(recordId)}
        );

        if (cursor.moveToFirst()) {
            editTextMonth.setText(cursor.getString(1));
            editTextUnits.setText(String.valueOf(cursor.getInt(2)));
            editTextRebate.setText(String.valueOf(cursor.getInt(4)));
        }

        cursor.close();

        // Update button
        buttonUpdate.setOnClickListener(v -> {

            String month = editTextMonth.getText().toString().trim();

            if (!month.isEmpty()) {
                month = month.substring(0, 1).toUpperCase()
                        + month.substring(1).toLowerCase();
            }

            String unitsInput = editTextUnits.getText().toString().trim();
            String rebateInput = editTextRebate.getText().toString().trim();

            // Validate empty fields
            if (month.isEmpty() || unitsInput.isEmpty() || rebateInput.isEmpty()) {
                Toast.makeText(this,
                        "Please complete all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate month
            if (!month.equals("January")
                    && !month.equals("February")
                    && !month.equals("March")
                    && !month.equals("April")
                    && !month.equals("May")
                    && !month.equals("June")
                    && !month.equals("July")
                    && !month.equals("August")
                    && !month.equals("September")
                    && !month.equals("October")
                    && !month.equals("November")
                    && !month.equals("December")) {

                Toast.makeText(this,
                        "Please enter a valid month",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int units;
            int rebate;

            try {
                units = Integer.parseInt(unitsInput);
                rebate = Integer.parseInt(rebateInput);
            } catch (NumberFormatException e) {
                Toast.makeText(this,
                        "Please enter valid numeric values",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate electricity usage
            if (units < 1 || units > 1000) {
                Toast.makeText(this,
                        "Units must be between 1 and 1000",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate rebate
            if (rebate < 0 || rebate > 5) {
                Toast.makeText(this,
                        "Rebate must be between 0 and 5",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Calculate electricity charges
            double totalCharges = 0;

            if (units <= 200) {
                totalCharges = units * 0.218;
            } else if (units <= 300) {
                totalCharges = (200 * 0.218)
                        + ((units - 200) * 0.334);
            } else if (units <= 600) {
                totalCharges = (200 * 0.218)
                        + (100 * 0.334)
                        + ((units - 300) * 0.516);
            } else {
                totalCharges = (200 * 0.218)
                        + (100 * 0.334)
                        + (300 * 0.516)
                        + ((units - 600) * 0.546);
            }

            double finalCost = totalCharges
                    - (totalCharges * rebate / 100.0);

            // Update existing database record
            SQLiteDatabase updateDB = dbHelper.getWritableDatabase();

            updateDB.execSQL(
                    "UPDATE electricity_bill SET month = ?, units = ?, " +
                            "totalCharges = ?, rebate = ?, finalCost = ? WHERE id = ?",
                    new Object[]{
                            month,
                            units,
                            totalCharges,
                            rebate,
                            finalCost,
                            recordId
                    }
            );

            Toast.makeText(this,
                    "Bill record updated successfully",
                    Toast.LENGTH_SHORT).show();

            // Return to Bill Details
            finish();
        });

        // Back button
        buttonBack.setOnClickListener(v -> {
            finish();
        });
    }
}
