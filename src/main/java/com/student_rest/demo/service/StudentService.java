package com.student_rest.demo.service;

import com.student_rest.demo.model.Course;
import com.student_rest.demo.model.Student;
import com.student_rest.demo.repository.CourseRepository;
import com.student_rest.demo.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;
import java.util.Optional;


@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository, CourseRepository courseRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public Student authenticate(String email, String rawPassword) {
        Optional<Student> studentOpt = studentRepository.findByEmail(email);
        if (studentOpt.isPresent() && passwordEncoder.matches(rawPassword, studentOpt.get().getPassword())) {
            return studentOpt.get();
        }
        return null;
    }

    // Register new student
    public Student registerStudent(Student student) {
        // hash the password
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        return studentRepository.save(student);
    }

    // Get ALL students
    @Cacheable("students")
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    ///Find student by ID
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    ///Find student by email
    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    // Assign student to a couse
    // @Transactional
    // public Student allocateCourse(Long studentId, Long courseId) {
    //     Student student = studentRepository.findById(studentId)
    //             .orElseThrow(() -> new RuntimeException("Student not found"));

    //     Course course = courseRepository.findById(courseId)
    //             .orElseThrow(() -> new RuntimeException("Course not found"));

    //     student.getCourses().add(course);
    //     return studentRepository.save(student);
    // }


    public Student allocateCourse(Long studentId, Long courseId) {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        Optional<Course> courseOpt = courseRepository.findById(courseId);

        if (studentOpt.isEmpty() || courseOpt.isEmpty()) {
            throw new RuntimeException("Student or Course not found");
        }

        Student student = studentOpt.get();
        Course course = courseOpt.get();

        student.getCourses().add(course); 

        return studentRepository.save(student);
    }

    
    // update student coarses
    @Transactional
    public Student updateStudentCourses(Long studentId, List<Long> courseIds) {
        Student student = studentRepository.findById(studentId).orElseThrow(() -> new RuntimeException("Student not found"));

        student.getCourses().clear(); // remove old courses
        for (Long courseId : courseIds) {
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new RuntimeException("Course not found"));
            student.getCourses().add(course);
        }

        return studentRepository.save(student);
    }

    // remove student
    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    public Student login(String email, String password) {
        Optional<Student> studentOpt = studentRepository.findByEmail(email);
        
        if (studentOpt.isPresent() && studentOpt.get().getPassword().equals(password)) {
            return studentOpt.get();
        }
        
        return null;
    }

}