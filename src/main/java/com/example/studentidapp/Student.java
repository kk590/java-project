package com.example.studentidapp;

import java.sql.Timestamp;

public class Student {
    private int id;
    private String studentNo;
    private String fullName;
    private String email;
    private String passwordHash;
    private String photoPath;
    private Timestamp createdAt;

    public Student() {}

    public Student(int id, String studentNo, String fullName, String email,
                   String passwordHash, String photoPath, Timestamp createdAt) {
        this.id = id;
        this.studentNo = studentNo;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.photoPath = photoPath;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
