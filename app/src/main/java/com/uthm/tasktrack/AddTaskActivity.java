package com.uthm.tasktrack;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTaskTitle, etTaskDesc, etCourseTag, etChecklistInput;
    private Spinner spPriority;
    private TextView tvSelectedDateTime, tvChecklistPreview;
    private long selectedDueMillis = 0L;
    private final List<ChecklistItem> checklistItems = new ArrayList<>();
    private final Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskDesc = findViewById(R.id.etTaskDesc);
        etCourseTag = findViewById(R.id.etCourseTag);
        etChecklistInput = findViewById(R.id.etChecklistInput);
        spPriority = findViewById(R.id.spPriority);
        tvSelectedDateTime = findViewById(R.id.tvSelectedDateTime);
        tvChecklistPreview = findViewById(R.id.tvChecklistPreview);

        MaterialButton btnPickDateTime = findViewById(R.id.btnPickDateTime);
        MaterialButton btnAddChecklist = findViewById(R.id.btnAddChecklist);
        MaterialButton btnSaveTask = findViewById(R.id.btnSaveTask);

        String[] priorities = {"High", "Medium", "Low"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, priorities);
        spPriority.setAdapter(adapter);
        spPriority.setSelection(1);

        btnPickDateTime.setOnClickListener(v -> openDateTimePicker());

        btnAddChecklist.setOnClickListener(v -> {
            String step = etChecklistInput.getText().toString().trim();
            if (!TextUtils.isEmpty(step)) {
                checklistItems.add(new ChecklistItem(step, false));
                etChecklistInput.setText("");
                refreshChecklistPreview();
            }
        });

        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void openDateTimePicker() {
        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    new TimePickerDialog(this, (timeView, hourOfDay, minute) -> {
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        calendar.set(Calendar.MINUTE, minute);
                        calendar.set(Calendar.SECOND, 0);

                        selectedDueMillis = calendar.getTimeInMillis();
                        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
                        tvSelectedDateTime.setText(getString(R.string.deadline_label, sdf.format(calendar.getTime())));
                    }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.show();
    }

    private void refreshChecklistPreview() {
        if (checklistItems.isEmpty()) {
            tvChecklistPreview.setText("");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < checklistItems.size(); i++) {
            sb.append(i + 1).append(". ").append(checklistItems.get(i).getText()).append("\n");
        }
        tvChecklistPreview.setText(sb.toString().trim());
    }

    private void saveTask() {
        String title = etTaskTitle.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            etTaskTitle.setError("Task title is required");
            return;
        }

        String desc = etTaskDesc.getText().toString().trim();
        String course = etCourseTag.getText().toString().trim();
        String priority = spPriority.getSelectedItem().toString();

        LocalStorageManager localStorage = new LocalStorageManager(this);
        String taskId = String.valueOf(System.currentTimeMillis());

        try {
            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("task track_tasks");
            String pushKey = dbRef.push().getKey();
            if (pushKey != null) {
                taskId = pushKey;
            }

            TaskItem newTask = new TaskItem(
                    taskId,
                    title,
                    desc,
                    course,
                    priority,
                    selectedDueMillis,
                    false,
                    new ArrayList<>(checklistItems)
            );

            localStorage.addTask(newTask);
            dbRef.child(taskId).setValue(newTask);
        } catch (Exception e) {
            TaskItem fallbackTask = new TaskItem(
                    taskId,
                    title,
                    desc,
                    course,
                    priority,
                    selectedDueMillis,
                    false,
                    new ArrayList<>(checklistItems)
            );
            localStorage.addTask(fallbackTask);
        }

        if (selectedDueMillis > 0) {
            ReminderScheduler.scheduleTaskReminder(this, taskId, title, course, selectedDueMillis);
        }

        Toast.makeText(this, "Task saved!", Toast.LENGTH_SHORT).show();
        finish();
    }
}