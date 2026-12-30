package com.uthm.tasktrack;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LocalStorageManager {

    private static final String TAG = "LocalStorageManager";
    private static final String PREF_NAME = "TaskTrackLocalPrefs";
    private static final String KEY_TASKS_JSON = "tasks_json";
    private static final String KEY_NOTES_JSON = "notes_json";
    private static final String KEY_USERS_JSON = "users_json";

    private final SharedPreferences prefs;

    public LocalStorageManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // --- TASK MANAGEMENT ---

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
            Log.e(TAG, "Error loading tasks from local storage", e);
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
                Log.e(TAG, "Error saving task to JSON", e);
            }
        }
        prefs.edit().putString(KEY_TASKS_JSON, array.toString()).apply();
    }

    public void addTask(TaskItem newTask) {
        List<TaskItem> current = loadTasks();
        current.add(newTask);
        saveTasks(current);
    }

    public TaskItem getTaskById(String taskId) {
        if (taskId == null) return null;
        for (TaskItem item : loadTasks()) {
            if (Objects.equals(taskId, item.getId())) {
                return item;
            }
        }
        return null;
    }

    public void updateTask(TaskItem updatedTask) {
        if (updatedTask == null || updatedTask.getId() == null) return;
        List<TaskItem> current = loadTasks();
        for (int i = 0; i < current.size(); i++) {
            if (Objects.equals(current.get(i).getId(), updatedTask.getId())) {
                current.set(i, updatedTask);
                break;
            }
        }
        saveTasks(current);
    }

    public void updateTaskCompleted(String taskId, boolean completed) {
        if (taskId == null) return;
        List<TaskItem> current = loadTasks();
        for (TaskItem item : current) {
            if (Objects.equals(taskId, item.getId())) {
                item.setCompleted(completed);
                break;
            }
        }
        saveTasks(current);
    }

    public void deleteTask(String taskId) {
        if (taskId == null) return;
        List<TaskItem> current = loadTasks();
        current.removeIf(item -> Objects.equals(taskId, item.getId()));
        saveTasks(current);
    }

    // --- NOTES MANAGEMENT ---

    public List<NoteItem> loadNotes() {
        List<NoteItem> result = new ArrayList<>();
        String jsonStr = prefs.getString(KEY_NOTES_JSON, "[]");
        try {
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) continue;
                NoteItem note = new NoteItem(
                        obj.optString("id", ""),
                        obj.optString("content", ""),
                        obj.optString("courseTag", ""),
                        obj.optLong("createdAt", System.currentTimeMillis())
                );
                result.add(note);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error loading notes", e);
        }
        return result;
    }

    public void saveNotes(List<NoteItem> notes) {
        JSONArray array = new JSONArray();
        for (NoteItem note : notes) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", note.getId() != null ? note.getId() : "");
                obj.put("content", note.getContent() != null ? note.getContent() : "");
                obj.put("courseTag", note.getCourseTag() != null ? note.getCourseTag() : "");
                obj.put("createdAt", note.getCreatedAt());
                array.put(obj);
            } catch (JSONException e) {
                Log.e(TAG, "Error saving note", e);
            }
        }
        prefs.edit().putString(KEY_NOTES_JSON, array.toString()).apply();
    }

    public void addNote(NoteItem newNote) {
        List<NoteItem> current = loadNotes();
        current.add(0, newNote);
        saveNotes(current);
    }

    // --- USER MANAGEMENT ---

    public boolean registerUser(String email, String password, String name, String course) {
        String jsonStr = prefs.getString(KEY_USERS_JSON, "[]");
        try {
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                JSONObject u = array.optJSONObject(i);
                if (u != null && u.optString("email", "").equalsIgnoreCase(email)) {
                    return false; // User already exists
                }
            }

            JSONObject userObj = new JSONObject();
            userObj.put("email", email);
            userObj.put("password", password);
            userObj.put("name", name);
            userObj.put("course", course);
            array.put(userObj);

            prefs.edit().putString(KEY_USERS_JSON, array.toString()).apply();
            return true;
        } catch (JSONException e) {
            Log.e(TAG, "Error registering user", e);
            return false;
        }
    }

    public boolean validateUser(String inputEmailOrName, String password) {
        String jsonStr = prefs.getString(KEY_USERS_JSON, "[]");
        try {
            JSONArray array = new JSONArray(jsonStr);
            if (array.length() == 0) {
                // If no users registered yet, allow initial login
                return true;
            }
            for (int i = 0; i < array.length(); i++) {
                JSONObject u = array.optJSONObject(i);
                if (u != null) {
                    String uEmail = u.optString("email", "");
                    String uName = u.optString("name", "");
                    String uPass = u.optString("password", "");
                    if ((uEmail.equalsIgnoreCase(inputEmailOrName) || uName.equalsIgnoreCase(inputEmailOrName))
                            && uPass.equals(password)) {
                        return true;
                    }
                }
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error validating user", e);
        }
        return false;
    }

    public String getUserFullName(String emailOrName) {
        String jsonStr = prefs.getString(KEY_USERS_JSON, "[]");
        try {
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                JSONObject u = array.optJSONObject(i);
                if (u != null) {
                    String uEmail = u.optString("email", "");
                    String uName = u.optString("name", "");
                    if (uEmail.equalsIgnoreCase(emailOrName) || uName.equalsIgnoreCase(emailOrName)) {
                        return uName;
                    }
                }
            }
        } catch (JSONException ignored) {}
        return emailOrName;
    }

    public String getUserCourse(String emailOrName) {
        String jsonStr = prefs.getString(KEY_USERS_JSON, "[]");
        try {
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                JSONObject u = array.optJSONObject(i);
                if (u != null) {
                    String uEmail = u.optString("email", "");
                    String uName = u.optString("name", "");
                    if (uEmail.equalsIgnoreCase(emailOrName) || uName.equalsIgnoreCase(emailOrName)) {
                        return u.optString("course", "");
                    }
                }
            }
        } catch (JSONException ignored) {}
        return "";
    }
}
