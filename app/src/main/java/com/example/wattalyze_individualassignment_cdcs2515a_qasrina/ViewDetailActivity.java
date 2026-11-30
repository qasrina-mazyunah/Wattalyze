package com.example.wattalyze_individualassignment_cdcs2515a_qasrina;

import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.TextView;
import android.widget.Button;
import android.content.Intent;
import android.app.AlertDialog;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ViewDetailActivity extends AppCompatActivity {

    DataHelper dbHelper;

    TextView textViewMonth;
    TextView textViewUnits;
    TextView textViewTotalCharges;
    TextView textViewRebate;
    TextView textViewFinalCost;

    Button buttonBack;
    Button buttonEdit;
    Button buttonDelete;

    int recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_detail);

        dbHelper = new DataHelper(this);

        textViewMonth = findViewById(R.id.textViewMonth);
        textViewUnits = findViewById(R.id.textViewUnits);
        textViewTotalCharges = findViewById(R.id.textViewTotalCharges);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewFinalCost = findViewById(R.id.textViewFinalCost);

        buttonBack = findViewById(R.id.buttonBack);
        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);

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

        // Back button
        buttonBack.setOnClickListener(v -> {
            finish();
        });

        // Edit button
        buttonEdit.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ViewDetailActivity.this,
                    UpdateRecordActivity.class
            );

            intent.putExtra("recordId", recordId);

            startActivity(intent);
        });

        // Delete button
        buttonDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(ViewDetailActivity.this)
                    .setTitle("Delete Bill Record")
                    .setMessage("Are you sure you want to delete this bill record?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        SQLiteDatabase deleteDB = dbHelper.getWritableDatabase();

                        deleteDB.delete(
                                "electricity_bill",
                                "id = ?",
                                new String[]{String.valueOf(recordId)}
                        );

                        Toast.makeText(
                                ViewDetailActivity.this,
                                "Bill record deleted successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    // Load record whenever this page becomes active
    @Override
    protected void onResume() {
        super.onResume();
        loadRecord();
    }

    // Retrieve and display selected bill
    private void loadRecord() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM electricity_bill WHERE id = ?",
                new String[]{String.valueOf(recordId)}
        );

        if (cursor.moveToFirst()) {

            textViewMonth.setText(cursor.getString(1));

            textViewUnits.setText(
                    String.valueOf(cursor.getInt(2)) + " kWh"
            );

            textViewTotalCharges.setText(
                    String.format(
                            java.util.Locale.US,
                            "RM %.2f",
                            cursor.getDouble(3)
                    )
            );

            textViewRebate.setText(
                    String.valueOf(cursor.getInt(4)) + "%"
            );

            textViewFinalCost.setText(
                    String.format(
                            java.util.Locale.US,
                            "RM %.2f",
                            cursor.getDouble(5)
                    )
            );
        }

        cursor.close();
    }
}
