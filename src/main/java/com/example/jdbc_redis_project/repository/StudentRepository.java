package com.example.jdbc_redis_project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.jdbc_redis_project.mapper.StudentMapper;
import com.example.jdbc_redis_project.model.Student;

@Repository
public class StudentRepository {

    private final JdbcTemplate jdbcTemplate;
    private final StudentMapper rowMapper;

    public StudentRepository(
            JdbcTemplate jdbcTemplate,
            StudentMapper rowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    // Insert a student.
    public int save(Student student) {

        String sql = """
                INSERT INTO student (name, email, age)
                VALUES (?, ?, ?)
                """;

        return jdbcTemplate.update(
                sql,
                student.getName(),
                student.getEmail(),
                student.getAge()
        );
    }

    // Find a student using ID.
    public Optional<Student> findById(Long id) {

        String sql = "SELECT * FROM student WHERE id = ?";

        List<Student> students = jdbcTemplate.query(
                sql, rowMapper, id
        );

        return students.stream().findFirst();
    }

    // Retrieve all students.
    public List<Student> findAll() {

        String sql = "SELECT * FROM student";

        return jdbcTemplate.query(sql, rowMapper);
    }

    // Check whether an email already exists.
    public boolean existsByEmail(String email) {

        String sql = """
                SELECT EXISTS(
                    SELECT 1 FROM student WHERE email = ?
                )
                """;

        Boolean exists = jdbcTemplate.queryForObject(
                sql, Boolean.class, email
        );

        return Boolean.TRUE.equals(exists);
    }

    // Update a student.
    public int update(Long id, Student student) {

        String sql = """
                UPDATE student
                SET name = ?, email = ?, age = ?
                WHERE id = ?
                """;

        return jdbcTemplate.update(
                sql,
                student.getName(),
                student.getEmail(),
                student.getAge(),
                id
        );
    }

    // Delete a student.
    public int deleteById(Long id) {

        String sql = "DELETE FROM student WHERE id = ?";

        return jdbcTemplate.update(sql, id);
    }

    // Find a student by email.
    public Optional<Student> findByEmail(String email) {

        String sql = "SELECT * FROM student WHERE email = ?";

        List<Student> students = jdbcTemplate.query(
                sql, rowMapper, email
        );

        return students.stream().findFirst();
    }
}
