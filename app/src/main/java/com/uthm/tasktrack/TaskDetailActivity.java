package com.uthm.tasktrack;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class TaskDetailActivity extends AppCompatActivity {

    private TextInputEditText etTaskTitle, etTaskDesc;
    private TextView tvSelectedDate, tvSelectedPriority, tvSelectedTag;
    private CheckBox cbCompleted;
    private MaterialButton btnToggleEdit, btnDeleteTask, btnSaveChanges;

    private LocalStorageManager localStorage;
    private TaskItem currentTask;
    private String taskId;
    private boolean isEditMode = false;
    private long selectedDueMillis = 0L;
    private String selectedPriority = "Medium";
    private String selectedTag = "";
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        localStorage = new LocalStorageManager(this);
        taskId = getIntent().getStringExtra("task_id");

        if (taskId != null) {
            currentTask = localStorage.getTaskById(taskId);
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        btnToggleEdit = findViewById(R.id.btnToggleEdit);
        cbCompleted = findViewById(R.id.cbCompleted);
        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskDesc = findViewById(R.id.etTaskDesc);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvSelectedPriority = findViewById(R.id.tvSelectedPriority);
        tvSelectedTag = findViewById(R.id.tvSelectedTag);
        btnDeleteTask = findViewById(R.id.btnDeleteTask);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);

        View rowDueDate = findViewById(R.id.rowDueDate);
        View rowPriority = findViewById(R.id.rowPriority);
        View rowTag = findViewById(R.id.rowTag);

        if (currentTask == null) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        populateTaskData();

        btnToggleEdit.setOnClickListener(v -> toggleEditMode(!isEditMode));

        rowDueDate.setOnClickListener(v -> {
            if (isEditMode) {
                openDateTimePicker();
            }
        });

        rowPriority.setOnClickListener(v -> {
            if (isEditMode) {
                cyclePriority();
            }
        });

        rowTag.setOnClickListener(v -> {
            if (isEditMode) {
                promptCourseTagEdit();
            }
        });

        cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            currentTask.setCompleted(isChecked);
            localStorage.updateTaskCompleted(taskId, isChecked);
        });

        btnSaveChanges.setOnClickListener(v -> saveTaskChanges());
        btnDeleteTask.setOnClickListener(v -> deleteTask());
    }

    private void populateTaskData() {
        etTaskTitle.setText(currentTask.getTitle());
        etTaskDesc.setText(currentTask.getDescription());
        cbCompleted.setChecked(currentTask.isCompleted());

        selectedDueMillis = currentTask.getDueDateMillis();
        selectedPriority = currentTask.getPriority() != null ? currentTask.getPriority() : "Medium";
        selectedTag = currentTask.getCourseTag() != null ? currentTask.getCourseTag() : "General";

        if (selectedDueMillis > 0) {
            tvSelectedDate.setText(dateFormat.format(new Date(selectedDueMillis)));
        } else {
            tvSelectedDate.setText(getString(R.string.no_deadline_selected));
        }

        tvSelectedPriority.setText(selectedPriority);
        tvSelectedTag.setText(selectedTag);
    }

    private void toggleEditMode(boolean enable) {
        isEditMode = enable;
        etTaskTitle.setEnabled(enable);
        etTaskDesc.setEnabled(enable);

        if (enable) {
            btnToggleEdit.setText("Cancel");
            Toast.makeText(this, "Edit mode active. Tap fields to change.", Toast.LENGTH_SHORT).show();
        } else {
            btnToggleEdit.setText(getString(R.string.edit));
            populateTaskData();
        }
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
                        tvSelectedDate.setText(dateFormat.format(calendar.getTime()));
                    }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.show();
    }

    private void cyclePriority() {
        if ("High".equalsIgnoreCase(selectedPriority)) {
            selectedPriority = "Medium";
        } else if ("Medium".equalsIgnoreCase(selectedPriority)) {
            selectedPriority = "Low";
        } else {
            selectedPriority = "High";
        }
        tvSelectedPriority.setText(selectedPriority);
    }

    private void promptCourseTagEdit() {
        final TextInputEditText input = new TextInputEditText(this);
        input.setText(selectedTag);
        new MaterialAlertDialogBuilder(this)
                .setTitle("Course Tag")
                .setView(input)
                .setPositiveButton("OK", (dialog, which) -> {
                    if (input.getText() != null) {
                        selectedTag = input.getText().toString().trim();
                        tvSelectedTag.setText(selectedTag);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveTaskChanges() {
        String newTitle = etTaskTitle.getText() != null ? etTaskTitle.getText().toString().trim() : "";
        if (newTitle.isEmpty()) {
            etTaskTitle.setError("Title cannot be empty");
            return;
        }

        currentTask.setTitle(newTitle);
        currentTask.setDescription(etTaskDesc.getText() != null ? etTaskDesc.getText().toString().trim() : "");
        currentTask.setDueDateMillis(selectedDueMillis);
        currentTask.setPriority(selectedPriority);
        currentTask.setCourseTag(selectedTag);

        localStorage.updateTask(currentTask);

        if (selectedDueMillis > 0) {
            ReminderScheduler.scheduleTaskReminder(this, currentTask.getId(), newTitle, selectedTag, selectedDueMillis);
        }

        Toast.makeText(this, "Task updated successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void deleteTask() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    localStorage.deleteTask(taskId);
                    Toast.makeText(TaskDetailActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
