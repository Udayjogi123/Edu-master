package com.example.edumaster;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String ADMIN_CODE = "SECRET123"; // TODO: change this & don't ship real apps with hardcoded codes

    private EditText nameEt, emailEt, passwordEt, adminCodeEt;
    private Spinner roleSpinner;
    private Button signupBtn, loginRedirectBtn;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private String selectedRole = "Student";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // layout below

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // UI
        nameEt = findViewById(R.id.et_Name);
        emailEt = findViewById(R.id.et_Email);
        passwordEt = findViewById(R.id.et_Password);
        adminCodeEt = findViewById(R.id.et_AdminCode);
        roleSpinner = findViewById(R.id.spinner_Role);
        signupBtn = findViewById(R.id.btn_Signup);
        loginRedirectBtn = findViewById(R.id.btn_LoginRedirect);
        progressBar = findViewById(R.id.progressBar);

        // Roles: allow Admin but guard with secret code
        String[] roles = {"Student", "Teacher", "Parent", "Admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles);
        roleSpinner.setAdapter(adapter);

        // Show/Hide admin code based on role
        roleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedRole = parent.getItemAtPosition(position).toString();
                if ("Admin".equals(selectedRole)) {
                    adminCodeEt.setVisibility(View.VISIBLE);
                } else {
                    adminCodeEt.setText("");
                    adminCodeEt.setVisibility(View.GONE);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { /* no-op */ }
        });

        signupBtn.setOnClickListener(v -> registerUser());

        loginRedirectBtn.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = safeText(nameEt);
        String email = safeText(emailEt);
        String password = safeText(passwordEt);
        String role = selectedRole; // from spinner
        String adminCode = safeText(adminCodeEt);

        // Validation
        if (TextUtils.isEmpty(name)) {
            nameEt.setError("Name required");
            nameEt.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEt.setError("Valid email required");
            emailEt.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            passwordEt.setError("Password must be at least 6 characters");
            passwordEt.requestFocus();
            return;
        }

        // Admin role requires correct secret code
        if ("Admin".equals(role) && !TextUtils.equals(ADMIN_CODE, adminCode)) {
            adminCodeEt.setError("Invalid admin code");
            Toast.makeText(this, "Invalid admin code", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        signupBtn.setEnabled(false);

        // Create user in Firebase Auth
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful()) {
                            progressBar.setVisibility(View.GONE);
                            signupBtn.setEnabled(true);
                            Toast.makeText(MainActivity.this, "Signup failed: " +
                                            (task.getException() != null ? task.getException().getMessage() : "Unknown error"),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        // Save profile to Firestore
                        String uid = mAuth.getCurrentUser().getUid();
                        Map<String, Object> user = new HashMap<>();
                        user.put("name", name);
                        user.put("email", email);
                        user.put("role", role);

                        db.collection("Users").document(uid).set(user)
                                .addOnSuccessListener(aVoid -> {
                                    progressBar.setVisibility(View.GONE);
                                    signupBtn.setEnabled(true);
                                    Toast.makeText(MainActivity.this, "Signup successful! Please login.", Toast.LENGTH_SHORT).show();
                                    mAuth.signOut();
                                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    progressBar.setVisibility(View.GONE);
                                    signupBtn.setEnabled(true);
                                    Toast.makeText(MainActivity.this, "Error saving data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                    }
                });
    }

    private String safeText(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
