package com.example.edumaster; // Replace with your package name

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import io.github.jan_tenner.supabase.client.SupabaseClient;
import io.github.jan_tenner.supabase.client.SupabaseClientBuilder;
import io.github.jan_tenner.supabase.client.storage.Storage;
import io.github.jan_tenner.supabase.client.realtime.Realtime;

public class AdminDashboardActivity extends AppCompatActivity {

    private SupabaseClient supabase;
    private Storage supabaseStorage;
    private Realtime supabaseRealtime;

    private MaterialCardView cardStudentData, cardAttendance, cardMarks, cardAssignments,
            cardNotifications, cardLeaveRequests, cardReports;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Initialize Supabase client
        supabase = SupabaseClientBuilder.create(
                "YOUR_SUPABASE_URL",
                "YOUR_SUP ABASE_API_KEY"
        );
        supabaseStorage = supabase.storage;
        supabaseRealtime = supabase.realtime;

        // Initialize CardViews
        cardStudentData = findViewById(R.id.cardStudentData);
        cardAttendance = findViewById(R.id.cardAttendance);
        cardMarks = findViewById(R.id.cardMarks);
        cardAssignments = findViewById(R.id.cardAssignments);
        cardNotifications = findViewById(R.id.cardNotifications);
        cardLeaveRequests = findViewById(R.id.cardLeaveRequests);
        cardReports = findViewById(R.id.cardReports);

        // Set up click listeners for each card
        cardStudentData.setOnClickListener(v -> navigateToFeature("Student Management"));
        cardAttendance.setOnClickListener(v -> navigateToFeature("Attendance"));
        cardMarks.setOnClickListener(v -> navigateToFeature("Marks"));
        cardAssignments.setOnClickListener(v -> navigateToFeature("Assignments"));
        cardNotifications.setOnClickListener(v -> navigateToFeature("Notifications"));
        cardLeaveRequests.setOnClickListener(v -> navigateToFeature("Leave Requests"));
        cardReports.setOnClickListener(v -> navigateToFeature("Reports"));
    }

    private void navigateToFeature(String featureName) {
        Toast.makeText(this, "Navigating to " + featureName, Toast.LENGTH_SHORT).show();
        // In a real app, you would start a new activity here.
        // For example:
        // switch (featureName) {
        //     case "Student Management":
        //         startActivity(new Intent(this, StudentManagementActivity.class));
        //         break;
        //     case "Attendance":
        //         startActivity(new Intent(this, AttendanceActivity.class));
        //         break;
        //     // ... other cases
        // }
    }

    // --- Student Data Management ---
    // Placeholder method for adding a student
    public void addStudent(Student student) {
        // Here you would use Supabase PostgREST to insert a new row into the 'students' table
        // supabase.from("students").insert(student);
        // Toast.makeText(this, "Student added", Toast.LENGTH_SHORT).show();
    }

    // Placeholder method for editing a student
    public void editStudent(String studentId, Student updatedStudent) {
        // Here you would use Supabase PostgREST to update an existing row
        // supabase.from("students").update(updatedStudent).filter("id", "eq", studentId);
        // Toast.makeText(this, "Student updated", Toast.LENGTH_SHORT).show();
    }

    // Placeholder method for deleting a student
    public void deleteStudent(String studentId) {
        // Here you would use Supabase PostgREST to delete a row
        // supabase.from("students").delete().filter("id", "eq", studentId);
        // Toast.makeText(this, "Student deleted", Toast.LENGTH_SHORT).show();
    }

    // --- Upload Attendance/Marks/Assignments ---
    // This method shows how you would upload a file to Supabase Storage
    public void uploadFileToSupabase(byte[] fileBytes, String bucketName, String filePath) {
        try {
            // supabaseStorage.from(bucketName).upload(filePath, fileBytes);
            // Toast.makeText(this, "File uploaded successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("SupabaseUpload", "Upload failed: " + e.getMessage());
            Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // --- Send Notifications ---
    // This is a placeholder for sending real-time notifications via Supabase Realtime or a third-party service
    public void sendNotification(String message) {
        // Here you would use Supabase Realtime to broadcast a message to subscribers.
        // Or a service like Firebase Cloud Messaging (FCM).
        // supabaseRealtime.channel("notifications").broadcast("new_message", message);
        // Toast.makeText(this, "Notification sent", Toast.LENGTH_SHORT).show();
    }

    // --- Leave Requests & Reports ---
    // These features would involve more complex logic, such as:
    // 1. Leave Requests: fetching data from a 'leave_requests' table, updating the 'status' column on approval/rejection.
    // 2. Reports: Querying data (attendance, marks) from Supabase, then generating a PDF using a library like iText, or a chart using MPAndroidChart.
}