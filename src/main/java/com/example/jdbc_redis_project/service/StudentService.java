package com.example.jdbc_redis_project.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.jdbc_redis_project.dto.StudentRequest;
import com.example.jdbc_redis_project.dto.StudentResponse;
import com.example.jdbc_redis_project.exception.DuplicateEmailException;
import com.example.jdbc_redis_project.exception.StudentNotFoundException;
import com.example.jdbc_redis_project.model.Student;
import com.example.jdbc_redis_project.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    // Constructor injection.
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // --------------------------------------------------
    // 1. CREATE STUDENT
    // --------------------------------------------------

    public StudentResponse save(StudentRequest request) {

        // Check whether the email is already registered.
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(
                    "Email already exists: " + request.getEmail()
            );
        }

        // Convert request DTO into Student model.
        Student student = new Student();

        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setAge(request.getAge());

        // Save student in MySQL.
        studentRepository.save(student);

        Student savedStudent = studentRepository.findByEmail(
                student.getEmail()
        ).orElseThrow();

        return toResponse(savedStudent);
    }

    // --------------------------------------------------
    // 2. GET STUDENT BY ID
    // --------------------------------------------------

    public StudentResponse findById(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException(
                                "Student not found with ID: " + id
                        )
                );

        return toResponse(student);
    }

    // --------------------------------------------------
    // 3. GET ALL STUDENTS
    // --------------------------------------------------

    public List<StudentResponse> findAll() {

        return studentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // --------------------------------------------------
    // 4. UPDATE STUDENT
    // --------------------------------------------------

    public StudentResponse update(Long id, StudentRequest request) {

        // Verify that the student exists.
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException(
                                "Student not found with ID: " + id
                        )
                );

        // Only check email uniqueness if it has changed.
        if (!existingStudent.getEmail().equalsIgnoreCase(request.getEmail())
                && studentRepository.existsByEmail(request.getEmail())) {

            throw new DuplicateEmailException(
                    "Email already exists: " + request.getEmail()
            );
        }

        existingStudent.setName(request.getName());
        existingStudent.setEmail(request.getEmail());
        existingStudent.setAge(request.getAge());

        studentRepository.update(id, existingStudent);

        return toResponse(
                studentRepository.findById(id).orElseThrow()
        );
    }

    // --------------------------------------------------
    // 5. DELETE STUDENT
    // --------------------------------------------------

    public void deleteById(Long id) {

        // Verify that the student exists.
        if (studentRepository.findById(id).isEmpty()) {
            throw new StudentNotFoundException(
                    "Student not found with ID: " + id
            );
        }

        studentRepository.deleteById(id);
    }

    // --------------------------------------------------
    // 6. CONVERT MODEL TO RESPONSE DTO
    // --------------------------------------------------

    private StudentResponse toResponse(Student student) {

        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getAge(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }
}
