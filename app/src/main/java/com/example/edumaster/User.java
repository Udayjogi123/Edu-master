package com.example.edumaster;  // use your correct package

public class User {
    private String uid;
    private String email;
    private String role;
    private long registrationTimestamp;
    private long createdAt;

    // Empty constructor required for Firebase
    public User() {
    }

    // Full constructor
    public User(String uid, String email, String role, long createdAt) {
        this.uid = uid;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
        this.registrationTimestamp = System.currentTimeMillis();
    }

    // Getters & Setters
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
