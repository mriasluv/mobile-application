package com.uthm.tasktrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etStudentName, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etStudentName = findViewById(R.id.etStudentName);
        etPassword = findViewById(R.id.etPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnContinueStudent = findViewById(R.id.btnContinueStudent);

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

            String displayName = extractDisplayName(input);
            saveSessionAndOpenDashboard(displayName);
        });

        btnContinueStudent.setOnClickListener(v -> saveSessionAndOpenDashboard("Student"));
    }

    private String extractDisplayName(String input) {
        if (input.contains("@")) {
            return input.substring(0, input.indexOf("@"));
        }
        return input;
    }

    private void saveSessionAndOpenDashboard(String studentName) {
        SharedPreferences prefs = getSharedPreferences("TaskTrackPrefs", MODE_PRIVATE);
        prefs.edit().putString("student_name", studentName).apply();

        Toast.makeText(this, "Welcome, " + studentName + "!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("student_name", studentName);
        startActivity(intent);
        finish();
    }
}
