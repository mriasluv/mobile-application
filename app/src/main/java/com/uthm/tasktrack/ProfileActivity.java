package com.uthm.tasktrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileActivity extends AppCompatActivity {

    private TextInputEditText etProfileName, etProfileCourse;
    private MaterialSwitch switchReminders;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences("TaskTrackPrefs", MODE_PRIVATE);

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        etProfileName = findViewById(R.id.etProfileName);
        etProfileCourse = findViewById(R.id.etProfileCourse);
        switchReminders = findViewById(R.id.switchReminders);
        MaterialButton btnSaveProfile = findViewById(R.id.btnSaveProfile);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        loadProfileData();

        btnSaveProfile.setOnClickListener(v -> saveProfileData());
        btnLogout.setOnClickListener(v -> performSignOut());
    }

    private void loadProfileData() {
        String name = prefs.getString("student_name", "Student");
        String course = prefs.getString("student_course", "DAT 21503");
        boolean reminders = prefs.getBoolean("reminders_enabled", true);

        etProfileName.setText(name);
        etProfileCourse.setText(course);
        switchReminders.setChecked(reminders);
    }

    private void saveProfileData() {
        String newName = etProfileName.getText() != null ? etProfileName.getText().toString().trim() : "";
        String newCourse = etProfileCourse.getText() != null ? etProfileCourse.getText().toString().trim() : "";

        if (TextUtils.isEmpty(newName)) {
            etProfileName.setError("Name cannot be empty");
            return;
        }

        prefs.edit()
                .putString("student_name", newName)
                .putString("student_course", newCourse)
                .putBoolean("reminders_enabled", switchReminders.isChecked())
                .apply();

        Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void performSignOut() {
        prefs.edit().clear().apply();
        Toast.makeText(this, "Signed out", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
