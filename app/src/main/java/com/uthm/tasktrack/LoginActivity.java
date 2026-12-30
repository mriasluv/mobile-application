package com.uthm.tasktrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etStudentName, etPassword;
    private LocalStorageManager localStorage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        localStorage = new LocalStorageManager(this);

        etStudentName = findViewById(R.id.etStudentName);
        etPassword = findViewById(R.id.etPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnContinueStudent = findViewById(R.id.btnContinueStudent);
        LinearLayout layoutSignUp = findViewById(R.id.layoutSignUp);

        btnLogin.setOnClickListener(v -> {
            String input = etStudentName.getText() != null ? etStudentName.getText().toString().trim() : "";
            String pass = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (TextUtils.isEmpty(input)) {
                etStudentName.setError("Please enter your name or student email");
                return;
            }
            if (TextUtils.isEmpty(pass)) {
                etPassword.setError("Please enter your password");
                return;
            }

            boolean isValid = localStorage.validateUser(input, pass);
            if (!isValid) {
                Toast.makeText(this, "Invalid credentials. Please check or Sign Up first.", Toast.LENGTH_SHORT).show();
                return;
            }

            String displayName = localStorage.getUserFullName(input);
            if (displayName == null || displayName.isEmpty()) {
                displayName = extractDisplayName(input);
            }
            String course = localStorage.getUserCourse(input);

            saveSessionAndOpenDashboard(displayName, input, course);
        });

        btnContinueStudent.setOnClickListener(v -> saveSessionAndOpenDashboard("Student", "student@uthm.edu.my", "DAT 21503"));

        if (layoutSignUp != null) {
            layoutSignUp.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
                startActivity(intent);
            });
        }
    }

    private String extractDisplayName(String input) {
        if (input.contains("@")) {
            return input.substring(0, input.indexOf("@"));
        }
        return input;
    }

    private void saveSessionAndOpenDashboard(String studentName, String email, String course) {
        SharedPreferences prefs = getSharedPreferences("TaskTrackPrefs", MODE_PRIVATE);
        prefs.edit()
                .putString("student_name", studentName)
                .putString("student_email", email)
                .putString("student_course", course)
                .apply();

        Toast.makeText(this, "Welcome, " + studentName + "!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("student_name", studentName);
        startActivity(intent);
        finish();
    }
}
