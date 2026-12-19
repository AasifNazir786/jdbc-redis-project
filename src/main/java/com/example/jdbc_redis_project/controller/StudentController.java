
package com.example.jdbc_redis_project.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.jdbc_redis_project.dto.StudentRequest;
import com.example.jdbc_redis_project.dto.StudentResponse;
import com.example.jdbc_redis_project.service.StudentService;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    // Constructor injection
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // CREATE STUDENT
    @PostMapping
    public ResponseEntity<String> createStudent(
            @RequestBody StudentRequest student) {

        studentService.save(student);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Student created successfully");
    }

    // GET STUDENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(
            @PathVariable Long id) {

        StudentResponse student = studentService.findById(id);

        return new ResponseEntity<>(student, HttpStatus.OK);
    }

    // GET ALL STUDENTS
    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {

        List<StudentResponse> students = studentService.findAll();

        return ResponseEntity.ok(students);
    }

    // UPDATE STUDENT
    @PutMapping("/{id}")
    public ResponseEntity<String> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentRequest student) {
        studentService.update(id, student);

        return ResponseEntity.ok("Student updated successfully");
    }

    // DELETE STUDENT
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable Long id) {

        studentService.deleteById(id);

        return ResponseEntity.ok("Student deleted successfully");
    }
}
