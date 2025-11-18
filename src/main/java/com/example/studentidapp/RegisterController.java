package com.example.studentidapp;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class RegisterController {

    @Autowired
    private StudentRepository studentRepository;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @RequestParam("studentNo") String studentNo,
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        Map<String, Object> response = new HashMap<>();

        // Validate passwords match
        if (!password.equals(confirmPassword)) {
            response.put("success", false);
            response.put("message", "Passwords do not match");
            return ResponseEntity.badRequest().body(response);
        }

        // Check if email already exists
        if (studentRepository.findByEmail(email).isPresent()) {
            response.put("success", false);
            response.put("message", "Email already registered");
            return ResponseEntity.badRequest().body(response);
        }

        // Hash password
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());

        // Handle photo upload
        String photoPath = null;
        if (photo != null && !photo.isEmpty()) {
            try {
                String uploadDir = "uploads/photos/";
                Files.createDirectories(Paths.get(uploadDir));
                String fileName = System.currentTimeMillis() + "_" + photo.getOriginalFilename();
                Path filePath = Paths.get(uploadDir + fileName);
                Files.write(filePath, photo.getBytes());
                photoPath = filePath.toString();
            } catch (IOException e) {
                response.put("success", false);
                response.put("message", "Failed to upload photo");
                return ResponseEntity.internalServerError().body(response);
            }
        }

        // Create student
        Student student = new Student();
        student.setStudentNo(studentNo);
        student.setFullName(fullName);
        student.setEmail(email);
        student.setPasswordHash(passwordHash);
        student.setPhotoPath(photoPath);

        try {
            int id = studentRepository.save(student);
            response.put("success", true);
            response.put("message", "Registration successful! Your ID is " + id);
            response.put("studentId", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Registration failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }

        return ResponseEntity.ok(response);
    }
}
