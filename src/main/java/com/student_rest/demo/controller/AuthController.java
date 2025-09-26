package com.student_rest.demo.controller;

import com.student_rest.demo.model.Student;
import com.student_rest.demo.service.StudentService;
import com.student_rest.demo.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final StudentService studentService;
    private final JwtUtil jwtUtil;

    public AuthController(StudentService studentService, JwtUtil jwtUtil) {
        this.studentService = studentService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        Student student = studentService.authenticate(email, password);
        if (student != null) {
            String token = jwtUtil.generateToken(student.getEmail());
            return ResponseEntity.ok(Map.of("token", token));
        } else {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        // For stateless JWT, logout can just be handled client-side by discarding the token
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}
