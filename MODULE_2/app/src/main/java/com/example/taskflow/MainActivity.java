
package com.example.taskflow;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private LinearLayout taskContainer;
    private TextView textProgress;
    private ArrayList<Task> tasks = new ArrayList<>();

    private String selectedCategory = "All";

    private SharedPreferences preferences;

    private final int PURPLE = Color.rgb(101, 88, 211);
    private final int DARK = Color.rgb(32, 36, 58);
    private final int GREY = Color.rgb(119, 125, 145);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskContainer = findViewById(R.id.taskContainer);
        textProgress = findViewById(R.id.textProgress);

        preferences = getSharedPreferences("TaskFlowData", MODE_PRIVATE);

        loadTasks();
        setupFilters();

        Button addButton = findViewById(R.id.buttonAddTask);
        addButton.setOnClickListener(v -> showAddTaskDialog());

        displayTasks();
    }

    private void setupFilters() {
        findViewById(R.id.buttonAll).setOnClickListener(v -> filterTasks("All"));
        findViewById(R.id.buttonPersonal).setOnClickListener(v -> filterTasks("Personal"));
        findViewById(R.id.buttonStudy).setOnClickListener(v -> filterTasks("Study"));
        findViewById(R.id.buttonWork).setOnClickListener(v -> filterTasks("Work"));
    }

    private void filterTasks(String category) {
        selectedCategory = category;
        displayTasks();
    }

    private void showAddTaskDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText taskInput = new EditText(this);
        taskInput.setHint("Enter task name");
        taskInput.setSingleLine(true);
        layout.addView(taskInput);

        Spinner categorySpinner = new Spinner(this);

        String[] categories = {"Personal", "Study", "Work"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(adapter);
        layout.addView(categorySpinner);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add New Task")
                .setView(layout)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String title = taskInput.getText().toString().trim();

                        if (title.isEmpty()) {
                            taskInput.setError("Please enter a task name");
                            return;
                        }

                        String category = categorySpinner.getSelectedItem().toString();

                        tasks.add(new Task(title, category, false));

                        saveTasks();
                        displayTasks();

                        dialog.dismiss();
                        Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show();
                    });
        });

        dialog.show();
    }

    private void displayTasks() {

        taskContainer.removeAllViews();

        int completed = 0;

        for (Task task : tasks) {
            if (task.completed) {
                completed++;
            }
        }

        textProgress.setText(completed + " of " + tasks.size() + " completed");

        int visibleTasks = 0;

        for (int i = 0; i < tasks.size(); i++) {

            Task task = tasks.get(i);

            if (!selectedCategory.equals("All")
                    && !task.category.equals(selectedCategory)) {
                continue;
            }

            visibleTasks++;

            final int position = i;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(12, 12, 12, 12);
            card.setBackgroundColor(Color.WHITE);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 0, 0, 12);
            card.setLayoutParams(cardParams);
            card.setElevation(3);

            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(task.title);
            checkBox.setTextColor(DARK);
            checkBox.setTextSize(15);
            checkBox.setChecked(task.completed);

            card.addView(checkBox, new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1
            ));

            TextView categoryLabel = new TextView(this);
            categoryLabel.setText(task.category);
            categoryLabel.setTextColor(PURPLE);
            categoryLabel.setTextSize(11);
            categoryLabel.setTypeface(null, Typeface.BOLD);
            categoryLabel.setPadding(8, 5, 8, 5);

            card.addView(categoryLabel);

            Button deleteButton = new Button(this);
            deleteButton.setText("Delete");
            deleteButton.setAllCaps(false);
            deleteButton.setTextSize(11);
            deleteButton.setTextColor(Color.RED);

            card.addView(deleteButton);

            checkBox.setOnCheckedChangeListener((button, checked) -> {
                task.completed = checked;
                saveTasks();
                displayTasks();
            });

            deleteButton.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Delete Task")
                        .setMessage("Are you sure you want to delete this task?")
                        .setPositiveButton("Delete", (d, which) -> {
                            tasks.remove(position);
                            saveTasks();
                            displayTasks();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });

            taskContainer.addView(card);
        }

        if (visibleTasks == 0) {
            TextView empty = new TextView(this);
            empty.setText(tasks.isEmpty()
                    ? "No tasks yet. Add your first task!"
                    : "No tasks in this category.");
            empty.setTextColor(GREY);
            empty.setTextSize(14);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(24, 24, 24, 24);

            taskContainer.addView(empty);
        }
    }

    private void saveTasks() {

        JSONArray array = new JSONArray();

        try {
            for (Task task : tasks) {
                JSONObject object = new JSONObject();

                object.put("title", task.title);
                object.put("category", task.category);
                object.put("completed", task.completed);

                array.put(object);
            }

            preferences.edit()
                    .putString("tasks", array.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTasks() {

        String savedData = preferences.getString("tasks", "[]");

        try {
            JSONArray array = new JSONArray(savedData);

            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);

                tasks.add(new Task(
                        object.getString("title"),
                        object.getString("category"),
                        object.getBoolean("completed")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static class Task {

        String title;
        String category;
        boolean completed;

        Task(String title, String category, boolean completed) {
            this.title = title;
            this.category = category;
            this.completed = completed;
        }
    }
}
