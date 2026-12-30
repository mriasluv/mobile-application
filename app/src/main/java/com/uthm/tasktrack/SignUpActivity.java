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

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText etName, etCourse, etEmail, etPassword, etConfirmPassword;
    private LocalStorageManager localStorage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        localStorage = new LocalStorageManager(this);

        etName = findViewById(R.id.etSignUpName);
        etCourse = findViewById(R.id.etSignUpCourse);
        etEmail = findViewById(R.id.etSignUpEmail);
        etPassword = findViewById(R.id.etSignUpPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        LinearLayout layoutSignIn = findViewById(R.id.layoutSignIn);

        btnRegister.setOnClickListener(v -> performRegistration());
        layoutSignIn.setOnClickListener(v -> finish());
    }

    private void performRegistration() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String course = etCourse.getText() != null ? etCourse.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            etName.setError("Full Name is required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError(getString(R.string.passwords_dont_match));
            return;
        }

        boolean success = localStorage.registerUser(email, password, name, course);
        if (!success) {
            Toast.makeText(this, getString(R.string.user_already_exists), Toast.LENGTH_SHORT).show();
            return;
        }

        // Save session
        SharedPreferences prefs = getSharedPreferences("TaskTrackPrefs", MODE_PRIVATE);
        prefs.edit()
                .putString("student_name", name)
                .putString("student_email", email)
                .putString("student_course", course)
                .apply();

        Toast.makeText(this, getString(R.string.register_success), Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
        intent.putExtra("student_name", name);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
