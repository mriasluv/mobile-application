package com.uthm.tasktrack;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class LocalStorageManager {

    private static final String PREF_NAME = "TaskTrackLocalPrefs";
    private static final String KEY_TASKS_JSON = "tasks_json";

    private final SharedPreferences prefs;

    public LocalStorageManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public List<TaskItem> loadTasks() {
        List<TaskItem> result = new ArrayList<>();
        String jsonStr = prefs.getString(KEY_TASKS_JSON, "[]");
        try {
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) continue;

                List<ChecklistItem> checklist = new ArrayList<>();
                JSONArray checkArray = obj.optJSONArray("checklist");
                if (checkArray != null) {
                    for (int j = 0; j < checkArray.length(); j++) {
                        JSONObject cObj = checkArray.optJSONObject(j);
                        if (cObj != null) {
                            checklist.add(new ChecklistItem(
                                    cObj.optString("text", ""),
                                    cObj.optBoolean("completed", false)
                            ));
                        }
                    }
                }

                TaskItem task = new TaskItem(
                        obj.optString("id", ""),
                        obj.optString("title", ""),
                        obj.optString("description", ""),
                        obj.optString("courseTag", ""),
                        obj.optString("priority", "Medium"),
                        obj.optLong("dueDateMillis", 0L),
                        obj.optBoolean("completed", false),
                        checklist
                );
                result.add(task);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return result;
    }

    public void saveTasks(List<TaskItem> tasks) {
        JSONArray array = new JSONArray();
        for (TaskItem task : tasks) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", task.getId() != null ? task.getId() : "");
                obj.put("title", task.getTitle() != null ? task.getTitle() : "");
                obj.put("description", task.getDescription() != null ? task.getDescription() : "");
                obj.put("courseTag", task.getCourseTag() != null ? task.getCourseTag() : "");
                obj.put("priority", task.getPriority() != null ? task.getPriority() : "Medium");
                obj.put("dueDateMillis", task.getDueDateMillis());
                obj.put("completed", task.isCompleted());

                JSONArray checkArray = new JSONArray();
                if (task.getChecklist() != null) {
                    for (ChecklistItem item : task.getChecklist()) {
                        JSONObject cObj = new JSONObject();
                        cObj.put("text", item.getText() != null ? item.getText() : "");
                        cObj.put("completed", item.isCompleted());
                        checkArray.put(cObj);
                    }
                }
                obj.put("checklist", checkArray);
                array.put(obj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        prefs.edit().putString(KEY_TASKS_JSON, array.toString()).apply();
    }

    public void addTask(TaskItem newTask) {
        List<TaskItem> current = loadTasks();
        current.add(newTask);
        saveTasks(current);
    }

    public void updateTaskCompleted(String taskId, boolean completed) {
        if (taskId == null) return;
        List<TaskItem> current = loadTasks();
        for (TaskItem item : current) {
            if (taskId.equals(item.getId())) {
                item.setCompleted(completed);
                break;
            }
        }
        saveTasks(current);
    }

    public void deleteTask(String taskId) {
        if (taskId == null) return;
        List<TaskItem> current = loadTasks();
        current.removeIf(item -> taskId.equals(item.getId()));
        saveTasks(current);
    }
}
