package com.example.studentidapp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class IdCardController {

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping("/idcard")
    public ResponseEntity<Map<String, Object>> getIdCard(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "You are not logged in");
            return ResponseEntity.status(401).body(response);
        }

        Optional<Student> optStudent = studentRepository.findById(userId);
        if (!optStudent.isPresent()) {
            response.put("success", false);
            response.put("message", "User not found");
            return ResponseEntity.status(404).body(response);
        }

        Student student = optStudent.get();

        Map<String, Object> idCard = new HashMap<>();
        idCard.put("studentNo", student.getStudentNo());
        idCard.put("fullName", student.getFullName());
        idCard.put("email", student.getEmail());
        idCard.put("photoPath", student.getPhotoPath());
        idCard.put("issuedAt", student.getCreatedAt());

        // Check if photo exists
        if (student.getPhotoPath() != null) {
            File photoFile = new File(student.getPhotoPath());
            idCard.put("photoExists", photoFile.exists());
        } else {
            idCard.put("photoExists", false);
        }

        response.put("success", true);
        response.put("idCard", idCard);

        return ResponseEntity.ok(response);
    }
}
