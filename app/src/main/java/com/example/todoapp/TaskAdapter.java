package com.example.todoapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import org.json.JSONArray;
import java.util.ArrayList;

public class TaskAdapter extends ArrayAdapter<String> {
    private Context context;
    private ArrayList<String> tasks;
    private SharedPreferences prefs;
    private static final String KEY_TASKS = "tasks";

    public TaskAdapter(Context context, ArrayList<String> tasks, SharedPreferences prefs) {
        super(context, 0, tasks);
        this.context = context;
        this.tasks = tasks;
        this.prefs = prefs;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        }

        TextView taskName = convertView.findViewById(R.id.taskName);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDelete);

        final String task = tasks.get(position);
        taskName.setText(task);

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // remove item
                String removed = tasks.remove(position);
                notifyDataSetChanged();

                // save updated list to SharedPreferences
                saveTasksToPrefs();

                Toast.makeText(context, "Deleted: " + removed, Toast.LENGTH_SHORT).show();
            }
        });

        return convertView;
    }

    private void saveTasksToPrefs() {
        JSONArray jsonArray = new JSONArray();
        for (String s : tasks) {
            jsonArray.put(s);
        }
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TASKS, jsonArray.toString());
        editor.apply();
    }
}
