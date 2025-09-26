package com.student_rest.demo.controller;

import com.student_rest.demo.model.Student;
import com.student_rest.demo.service.StudentService;
import com.student_rest.demo.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.student_rest.demo.security.JwtUtil;

import java.util.List;
import java.util.Map;
import java.util.Optional;



@RestController
@RequestMapping("/api/students")
public class StudentController {
    
    private final StudentService studentService;
    private final JwtUtil jwtUtil;

    public StudentController(StudentService studentService, JwtUtil jwtUtil) {
        this.studentService = studentService;
        this.jwtUtil = jwtUtil;
    }
    

    // register a student
    @PostMapping("/register")
    public ResponseEntity<Student> registerStudent(@RequestBody Student student) {
        Student savedStudent = studentService.registerStudent(student);
        return ResponseEntity.ok(savedStudent);
    }

    // Get all students
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    // Get student by id
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get student by email
    public Optional<Student> getStudentByEmail(String email) {
        return studentService.getStudentByEmail(email);
    }

    // assign student to course
    @PostMapping("/{studentId}/courses/{courseId}")
    public ResponseEntity<Student> allocateCourse(@PathVariable Long studentId, @PathVariable Long courseId) {
        
        Student updatedStudent = studentService.allocateCourse(studentId, courseId);
        return ResponseEntity.ok(updatedStudent);
    }

    // Update student courses 
    @PutMapping("/{studentId}/courses")
    public ResponseEntity<Student> updateStudentCourses(
            @PathVariable Long studentId,
            @RequestBody List<Long> courseIds) {
        return ResponseEntity.ok(studentService.updateStudentCourses(studentId, courseIds));
    }

    // remove student
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(Map.of("message", "Student deleted successfully"));
    }

    @PostMapping("/test-json")
    public String testJson(@RequestBody Map<String, Object> data) {
        return "Got: " + data.toString();
    }

    @GetMapping("/me")
    public ResponseEntity<Student> getMyProfile(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7); // remove "Bearer "
        String email = jwtUtil.extractEmail(token);
        return studentService.getStudentByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}