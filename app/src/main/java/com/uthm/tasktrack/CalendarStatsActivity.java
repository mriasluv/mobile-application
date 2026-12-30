package com.uthm.tasktrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarStatsActivity extends AppCompatActivity {

    private TextView tvCompletionRate, tvDueCount, tvSelectedDateHeader;
    private RecyclerView rvDateTasks;
    private TaskAdapter taskAdapter;
    private LocalStorageManager localStorage;
    private final List<TaskItem> allTasks = new ArrayList<>();
    private final List<TaskItem> filteredTasks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar_stats);

        localStorage = new LocalStorageManager(this);

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        CalendarView calendarDeadlines = findViewById(R.id.calendarDeadlines);
        tvCompletionRate = findViewById(R.id.tvCompletionRate);
        tvDueCount = findViewById(R.id.tvDueCount);
        tvSelectedDateHeader = findViewById(R.id.tvSelectedDateHeader);
        rvDateTasks = findViewById(R.id.rvDateTasks);

        rvDateTasks.setLayoutManager(new LinearLayoutManager(this));
        taskAdapter = new TaskAdapter(filteredTasks, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onTaskClick(TaskItem task) {
                Intent intent = new Intent(CalendarStatsActivity.this, TaskDetailActivity.class);
                intent.putExtra("task_id", task.getId());
                startActivity(intent);
            }

            @Override
            public void onTaskCompletedChanged(TaskItem task, boolean isCompleted) {
                localStorage.updateTaskCompleted(task.getId(), isCompleted);
                loadTasksAndUpdateStats();
            }

            @Override
            public void onTaskLongClickDelete(TaskItem task) {
                localStorage.deleteTask(task.getId());
                loadTasksAndUpdateStats();
                Toast.makeText(CalendarStatsActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
            }
        });
        rvDateTasks.setAdapter(taskAdapter);

        calendarDeadlines.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            filterTasksByDate(year, month, dayOfMonth);
        });

        loadTasksAndUpdateStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasksAndUpdateStats();
    }

    private void loadTasksAndUpdateStats() {
        allTasks.clear();
        allTasks.addAll(localStorage.loadTasks());

        // Calculate Stats
        int total = allTasks.size();
        int completed = 0;
        int dueThisWeek = 0;

        Calendar now = Calendar.getInstance();
        now.set(Calendar.HOUR_OF_DAY, 0);
        now.set(Calendar.MINUTE, 0);
        now.set(Calendar.SECOND, 0);
        long startOfWeek = now.getTimeInMillis();
        long endOfWeek = startOfWeek + (7L * 24 * 60 * 60 * 1000);

        for (TaskItem t : allTasks) {
            if (t.isCompleted()) completed++;
            if (t.getDueDateMillis() >= startOfWeek && t.getDueDateMillis() <= endOfWeek) {
                dueThisWeek++;
            }
        }

        int rate = total > 0 ? (completed * 100) / total : 0;
        tvCompletionRate.setText(rate + "%");
        tvDueCount.setText(dueThisWeek + " Tasks");

        // Default filter for today's date
        Calendar today = Calendar.getInstance();
        filterTasksByDate(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));
    }

    private void filterTasksByDate(int year, int month, int dayOfMonth) {
        filteredTasks.clear();
        Calendar target = Calendar.getInstance();
        target.set(year, month, dayOfMonth, 0, 0, 0);
        long dayStart = target.getTimeInMillis();
        long dayEnd = dayStart + (24L * 60 * 60 * 1000);

        for (TaskItem task : allTasks) {
            if (task.getDueDateMillis() >= dayStart && task.getDueDateMillis() < dayEnd) {
                filteredTasks.add(task);
            }
        }

        tvSelectedDateHeader.setText(String.format("Deadlines on %02d/%02d/%d (%d tasks)", dayOfMonth, month + 1, year, filteredTasks.size()));
        taskAdapter.notifyDataSetChanged();
    }
}
