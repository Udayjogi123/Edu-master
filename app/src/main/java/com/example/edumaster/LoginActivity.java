package com.example.edumaster;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText emailEt, passwordEt;
    private Button loginBtn, signupBtn, forgotPasswordBtn;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;  // Firebase Authentication
    private FirebaseFirestore db; // Firestore

    // Hardcoded credentials for the admin user
    private static final String ADMIN_EMAIL = "admin@edumaster.com";
    private static final String ADMIN_PASSWORD = "admin123456";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize UI
        emailEt = findViewById(R.id.et_Email);
        passwordEt = findViewById(R.id.et_Password);
        loginBtn = findViewById(R.id.btn_Login);
        signupBtn = findViewById(R.id.btn_Signup);
        forgotPasswordBtn = findViewById(R.id.btn_Forgot_Password);
        progressBar = findViewById(R.id.progressBar);

        // Login button
        loginBtn.setOnClickListener(v -> loginUser());

        // Signup button
        signupBtn.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
        });

        // Forgot password
        forgotPasswordBtn.setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {
        String email = emailEt.getText().toString().trim();
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEt.setError("Enter valid email");
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        mAuth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            if (task.isSuccessful()) {
                Toast.makeText(LoginActivity.this, "Reset email sent", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(LoginActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loginUser() {
        String email = emailEt.getText().toString().trim();
        String password = passwordEt.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            emailEt.setError("Email required");
            emailEt.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEt.setError("Enter valid email");
            emailEt.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordEt.setError("Password required");
            passwordEt.requestFocus();
            return;
        }

        // 🌟 ADDED LOGIC FOR HARDCODED ADMIN ACCOUNT 🌟
        // This check bypasses Firebase for a specific admin user.
        if (email.equals(ADMIN_EMAIL) && password.equals(ADMIN_PASSWORD)) {
            Toast.makeText(LoginActivity.this, "Admin Login Successful!", Toast.LENGTH_SHORT).show();
            // We can directly redirect to the admin dashboard
            redirectToDashboard("Admin");
            return; // Important: Exit the method to stop further execution
        }

        progressBar.setVisibility(View.VISIBLE);

        // Firebase login for all other users
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        progressBar.setVisibility(View.GONE);
                        if (task.isSuccessful()) {
                            String uid = mAuth.getCurrentUser().getUid();

                            // Fetch role from Firestore for this user
                            db.collection("Users").document(uid).get()
                                    .addOnSuccessListener(documentSnapshot -> {
                                        if (documentSnapshot.exists()) {
                                            String role = documentSnapshot.getString("role");
                                            redirectToDashboard(role);
                                        } else {
                                            // Handle case where user is in Auth but not Firestore
                                            Toast.makeText(LoginActivity.this, "User data not found", Toast.LENGTH_LONG).show();
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    });

                        } else {
                            Toast.makeText(LoginActivity.this, "Login failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void redirectToDashboard(String role) {
        Intent intent;
        switch (role) {
            case "Admin":
                intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                break;
            case "Teacher":
                intent = new Intent(LoginActivity.this, TeacherDashboardActivity.class);
                break;
            case "Parent":
                intent = new Intent(LoginActivity.this, ParentDashboardActivity.class);
                break;
            case "Student":
            default:
                intent = new Intent(LoginActivity.this, StudentDashboardActivity.class);
                break;
        }
        startActivity(intent);
        finish();
    }
}
