package com.example.studentidapp;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private StudentRepository studentRepository;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        Optional<Student> optStudent = studentRepository.findByEmail(email);
        if (!optStudent.isPresent()) {
            response.put("success", false);
            response.put("message", "No account with that email");
            return ResponseEntity.badRequest().body(response);
        }

        Student student = optStudent.get();
        if (!BCrypt.checkpw(password, student.getPasswordHash())) {
            response.put("success", false);
            response.put("message", "Wrong password");
            return ResponseEntity.badRequest().body(response);
        }

        // Set session
        session.setAttribute("userId", student.getId());
        session.setAttribute("userName", student.getFullName());

        response.put("success", true);
        response.put("message", "Login successful");
        Map<String, Object> user = new HashMap<>();
        user.put("id", student.getId());
        user.put("name", student.getFullName());
        user.put("email", student.getEmail());
        response.put("user", user);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        session.invalidate();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logged out successfully");
        return ResponseEntity.ok(response);
    }
}
