
package com.example.expensetracker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView textTotalExpense;
    private TextView textExpenseCount;
    private TextView textEmpty;

    private LinearLayout expenseContainer;
    private Spinner spinnerCategory;
    private Button buttonAddExpense;

    private DatabaseHelper databaseHelper;

    private final String[] categories = {
            "All", "Food", "Travel", "Shopping",
            "Education", "Entertainment", "Other"
    };

    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Connect XML views
        textTotalExpense = findViewById(R.id.textTotalExpense);
        textExpenseCount = findViewById(R.id.textExpenseCount);
        textEmpty = findViewById(R.id.textEmpty);

        expenseContainer = findViewById(R.id.expenseContainer);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        buttonAddExpense = findViewById(R.id.buttonAddExpense);

        // Set category filter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerCategory.setAdapter(adapter);

        spinnerCategory.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        selectedCategory = categories[position];
                        displayExpenses();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        buttonAddExpense.setOnClickListener(
                v -> showAddExpenseDialog()
        );

        displayExpenses();
    }

    // Show Add Expense Dialog
    private void showAddExpenseDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText titleInput = new EditText(this);
        titleInput.setHint("Expense description");
        layout.addView(titleInput);

        EditText amountInput = new EditText(this);
        amountInput.setHint("Amount");
        amountInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER |
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        layout.addView(amountInput);

        Spinner categorySpinner = new Spinner(this);

        String[] expenseCategories = {
                "Food", "Travel", "Shopping",
                "Education", "Entertainment", "Other"
        };

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                expenseCategories
        );

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(categoryAdapter);
        layout.addView(categorySpinner);

        new AlertDialog.Builder(this)
                .setTitle("Add New Expense")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String title = titleInput.getText()
                            .toString().trim();

                    String amountText = amountInput.getText()
                            .toString().trim();

                    String category = categorySpinner
                            .getSelectedItem().toString();

                    if (title.isEmpty() || amountText.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Please enter all details",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    double amount;

                    try {
                        amount = Double.parseDouble(amountText);
                    } catch (NumberFormatException e) {
                        Toast.makeText(
                                this,
                                "Enter a valid amount",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    if (!Double.isFinite(amount) || amount <= 0) {
                        Toast.makeText(
                                this,
                                "Amount must be greater than zero",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    String date = new SimpleDateFormat(
                            "dd-MM-yyyy",
                            Locale.getDefault()
                    ).format(new Date());

                    Expense expense = new Expense(
                            title,
                            amount,
                            category,
                            date
                    );

                    long result = databaseHelper.addExpense(expense);

                    if (result != -1) {
                        Toast.makeText(
                                this,
                                "Expense added successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        displayExpenses();
                    } else {
                        Toast.makeText(
                                this,
                                "Unable to save expense",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Display Expenses
    private void displayExpenses() {

        expenseContainer.removeAllViews();

        ArrayList<Expense> allExpenses =
                databaseHelper.getAllExpenses();

        double total = 0;
        int count = 0;

        for (Expense expense : allExpenses) {

            total += expense.getAmount();
            count++;

            if (!selectedCategory.equals("All")
                    && !expense.getCategory().equals(selectedCategory)) {
                continue;
            }

            addExpenseCard(expense);
        }

        textTotalExpense.setText(
                String.format(Locale.getDefault(), "₹ %.2f", total)
        );

        textExpenseCount.setText(
                count + (count == 1
                        ? " transaction recorded"
                        : " transactions recorded")
        );

        textEmpty.setVisibility(
                expenseContainer.getChildCount() == 0
                        ? View.VISIBLE
                        : View.GONE
        );
    }

    // Create individual expense card
    private void addExpenseCard(Expense expense) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(24, 20, 24, 20);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 8, 0, 12);
        card.setLayoutParams(cardParams);

        TextView title = new TextView(this);
        title.setText(expense.getTitle());
        title.setTextColor(Color.BLACK);
        title.setTextSize(17);
        title.setTypeface(null, Typeface.BOLD);

        card.addView(title);

        TextView category = new TextView(this);
        category.setText(
                expense.getCategory() + " • " + expense.getDate()
        );
        category.setTextColor(Color.GRAY);
        category.setTextSize(13);

        card.addView(category);

        TextView amount = new TextView(this);
        amount.setText(
                String.format(
                        Locale.getDefault(),
                        "₹ %.2f",
                        expense.getAmount()
                )
        );
        amount.setTextColor(Color.rgb(108, 99, 255));
        amount.setTextSize(18);
        amount.setTypeface(null, Typeface.BOLD);

        card.addView(amount);

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");
        deleteButton.setAllCaps(false);

        deleteButton.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Expense")
                    .setMessage("Are you sure you want to delete this expense?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        databaseHelper.deleteExpense(expense.getId());
                        displayExpenses();

                        Toast.makeText(
                                this,
                                "Expense deleted",
                                Toast.LENGTH_SHORT
                        ).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        card.addView(deleteButton);

        expenseContainer.addView(card);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        databaseHelper.close();
    }
}
