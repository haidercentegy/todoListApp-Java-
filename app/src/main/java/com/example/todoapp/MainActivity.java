package com.example.todoapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONException;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText editTask;
    Button btnAdd;
    ListView listView;
    ArrayList<String> taskList;
    TaskAdapter adapter;

    SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "todo_prefs";
    private static final String KEY_TASKS = "tasks";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // views
        editTask = findViewById(R.id.editTask);
        btnAdd = findViewById(R.id.btnAdd);
        listView = findViewById(R.id.listView);

        // preferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // load tasks from SharedPreferences
        taskList = new ArrayList<>();
        loadTasks();

        // adapter (pass SharedPreferences so adapter can save on delete)
        adapter = new TaskAdapter(this, taskList, sharedPreferences);
        listView.setAdapter(adapter);

        // add button
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String task = editTask.getText().toString().trim();

                if (task.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter a task", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (taskList.contains(task)) {
                    Toast.makeText(MainActivity.this, "Task already exists!", Toast.LENGTH_SHORT).show();
                    return;
                }

                taskList.add(task);
                adapter.notifyDataSetChanged();
                editTask.setText("");
                saveTasks(); // save after add
                Toast.makeText(MainActivity.this, "Task added successfully", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Save the current taskList into SharedPreferences as JSON string
    private void saveTasks() {
        JSONArray jsonArray = new JSONArray();
        for (String s : taskList) {
            jsonArray.put(s);
        }
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_TASKS, jsonArray.toString());
        editor.apply();
    }

    // Load saved tasks (called in onCreate)
    private void loadTasks() {
        String saved = sharedPreferences.getString(KEY_TASKS, null);
        if (saved != null) {
            try {
                JSONArray arr = new JSONArray(saved);
                for (int i = 0; i < arr.length(); i++) {
                    taskList.add(arr.getString(i));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    // If you ever need to expose save from adapter, you can call this public method.
    public void saveTasksFromAdapter() {
        saveTasks();
    }
}
