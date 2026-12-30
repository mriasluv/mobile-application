package com.uthm.tasktrack;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onTaskClick(TaskItem task);
        void onTaskCompletedChanged(TaskItem task, boolean isCompleted);
        void onTaskLongClickDelete(TaskItem task);
    }

    private final List<TaskItem> taskList;
    private final OnTaskActionListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

    public TaskAdapter(List<TaskItem> taskList, OnTaskActionListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskItem task = taskList.get(position);
        holder.tvTitle.setText(task.getTitle());

        if (task.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        String course = (task.getCourseTag() != null && !task.getCourseTag().isEmpty())
                ? task.getCourseTag() : "General";
        String dueText = task.getDueDateMillis() > 0
                ? dateFormat.format(new Date(task.getDueDateMillis()))
                : "No deadline";
        holder.tvMeta.setText(String.format(Locale.getDefault(), "%s • %s", course, dueText));

        int totalChecks = task.getChecklist() != null ? task.getChecklist().size() : 0;
        if (totalChecks > 0) {
            int doneChecks = 0;
            for (ChecklistItem item : task.getChecklist()) {
                if (item.isCompleted()) doneChecks++;
            }
            holder.tvChecklistSummary.setVisibility(View.VISIBLE);
            holder.tvChecklistSummary.setText(holder.itemView.getContext().getString(
                    R.string.checklist_summary_format, doneChecks, totalChecks));
        } else {
            holder.tvChecklistSummary.setVisibility(View.GONE);
        }

        holder.tvPriority.setText(task.getPriority() != null ? task.getPriority() : "Medium");

        holder.cbCompleted.setOnCheckedChangeListener(null);
        holder.cbCompleted.setChecked(task.isCompleted());
        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setCompleted(isChecked);
            listener.onTaskCompletedChanged(task, isChecked);
        });

        holder.itemView.setOnClickListener(v -> listener.onTaskClick(task));

        holder.itemView.setOnLongClickListener(v -> {
            listener.onTaskLongClickDelete(task);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbCompleted;
        TextView tvTitle, tvMeta, tvChecklistSummary, tvPriority;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbCompleted = itemView.findViewById(R.id.cbTaskCompleted);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvMeta = itemView.findViewById(R.id.tvTaskMeta);
            tvChecklistSummary = itemView.findViewById(R.id.tvChecklistSummary);
            tvPriority = itemView.findViewById(R.id.tvPriorityBadge);
        }
    }
}
