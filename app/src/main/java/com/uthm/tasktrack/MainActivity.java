package com.uthm.tasktrack;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvGreeting, tvProgressPercent, tvProgressCount;
    private LinearProgressIndicator progressBarTasks;
    private TaskAdapter taskAdapter;
    private final List<TaskItem> taskList = new ArrayList<>();
    private DatabaseReference tasksRef;
    private LocalStorageManager localStorage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestNotificationPermissionIfNeeded();

        tvGreeting = findViewById(R.id.tvGreeting);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        tvProgressCount = findViewById(R.id.tvProgressCount);
        progressBarTasks = findViewById(R.id.progressBarTasks);
        RecyclerView rvTasks = findViewById(R.id.rvTasks);
        MaterialButton btnAddTask = findViewById(R.id.btnAddTask);
        MaterialButton btnOpenNotes = findViewById(R.id.btnOpenNotes);
        MaterialButton btnOpenCalendar = findViewById(R.id.btnOpenCalendar);
        ImageButton btnHeaderCalendar = findViewById(R.id.btnHeaderCalendar);
        ImageButton btnHeaderProfile = findViewById(R.id.btnHeaderProfile);

        updateGreeting();

        localStorage = new LocalStorageManager(this);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        taskAdapter = new TaskAdapter(taskList, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onTaskClick(TaskItem task) {
                Intent intent = new Intent(MainActivity.this, TaskDetailActivity.class);
                intent.putExtra("task_id", task.getId());
                startActivity(intent);
            }

            @Override
            public void onTaskCompletedChanged(TaskItem task, boolean isCompleted) {
                localStorage.updateTaskCompleted(task.getId(), isCompleted);
                updateProgressStats();

                if (tasksRef != null && task.getId() != null) {
                    try {
                        tasksRef.child(task.getId()).child("completed").setValue(isCompleted);
                    } catch (Exception ignored) {
                    }
                }
            }

            @Override
            public void onTaskLongClickDelete(TaskItem task) {
                localStorage.deleteTask(task.getId());
                loadLocalTasks();
                Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();

                if (tasksRef != null && task.getId() != null) {
                    try {
                        tasksRef.child(task.getId()).removeValue();
                    } catch (Exception ignored) {
                    }
                }
            }
        });
        rvTasks.setAdapter(taskAdapter);

        loadLocalTasks();

        btnAddTask.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddTaskActivity.class)));
        btnOpenNotes.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, NotesActivity.class)));

        if (btnOpenCalendar != null) {
            btnOpenCalendar.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CalendarStatsActivity.class)));
        }
        if (btnHeaderCalendar != null) {
            btnHeaderCalendar.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CalendarStatsActivity.class)));
        }
        if (btnHeaderProfile != null) {
            btnHeaderProfile.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ProfileActivity.class)));
        }

        initFirebaseTasksListener();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateGreeting();
        if (localStorage != null) {
            loadLocalTasks();
        }
    }

    private void updateGreeting() {
        SharedPreferences prefs = getSharedPreferences("TaskTrackPrefs", MODE_PRIVATE);
        String studentName = getIntent().getStringExtra("student_name");
        if (studentName == null || studentName.isEmpty()) {
            studentName = prefs.getString("student_name", "Student");
        }
        if (tvGreeting != null) {
            tvGreeting.setText(getString(R.string.greeting_format, studentName));
        }
    }

    private void loadLocalTasks() {
        taskList.clear();
        taskList.addAll(localStorage.loadTasks());
        taskAdapter.notifyDataSetChanged();
        updateProgressStats();
    }

    private void initFirebaseTasksListener() {
        try {
            tasksRef = FirebaseDatabase.getInstance().getReference("tasktrack_tasks");
            tasksRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    List<TaskItem> remoteTasks = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        TaskItem item = child.getValue(TaskItem.class);
                        if (item != null) {
                            if (item.getId() == null) item.setId(child.getKey());
                            remoteTasks.add(item);
                        }
                    }

                    if (!remoteTasks.isEmpty()) {
                        localStorage.saveTasks(remoteTasks);
                        taskList.clear();
                        taskList.addAll(remoteTasks);
                        taskAdapter.notifyDataSetChanged();
                        updateProgressStats();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    // Keep local list if Firebase is blocked or offline
                }
            });
        } catch (Exception ignored) {
            // Keep local list if google-services.json is not present
        }
    }

    private void updateProgressStats() {
        int total = taskList.size();
        int completed = 0;
        for (TaskItem t : taskList) {
            if (t.isCompleted()) completed++;
        }

        int percent = total > 0 ? (completed * 100) / total : 0;
        tvProgressPercent.setText(getString(R.string.progress_percent_format, percent));
        tvProgressCount.setText(getString(R.string.progress_count_format, completed, total));
        progressBarTasks.setProgress(percent, true);
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }
}
