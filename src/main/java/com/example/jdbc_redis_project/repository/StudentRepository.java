package com.example.jdbc_redis_project.repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.example.jdbc_redis_project.model.Student;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Repository
public class StudentRepository {

    private final JdbcTemplate jdbcTemplate;

    private final StringRedisTemplate redisTemplate;

    private final ObjectMapper objectMapper;

    private static final String STUDENT_KEY = "student:";

    private static final String ALL_STUDENTS_KEY = "students:all";

    public StudentRepository(JdbcTemplate jdbcTemplate, StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    RowMapper<Student> rowMapper = (rs, rowNum) -> {
        Student student = new Student(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getInt("age")
        );
        return student;
    };

    public int save(Student student) {

        String sql = """
                INSERT INTO student (name, email, age)
                VALUES (?, ?, ? )""";

        int result = jdbcTemplate.update(sql, student.getName(), 
                                    student.getEmail(), 
                                    student.getAge());
        if (result > 0) {
            redisTemplate.delete(ALL_STUDENTS_KEY);
        }
        return result;
    }

    public int[] saveAll(List<Student> students) {

        if (students == null || students.isEmpty()) {
            return new int[0];
        }

        String sql = "INSERT INTO student (name, email, age) VALUES (?, ?, ?)";

        int[] result = jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {

            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {

                Student student = students.get(i);

                ps.setString(1, student.getName());
                ps.setString(2, student.getEmail());
                ps.setInt(3, student.getAge());
            }

            @Override
            public int getBatchSize() {
                return students.size();
            }
        });

        redisTemplate.delete(ALL_STUDENTS_KEY);

        return result;
    }

    public List<Student> findAll() {

        try {
            String cachedData = redisTemplate.opsForValue().get(ALL_STUDENTS_KEY);
            if(cachedData != null){
                return objectMapper.readValue(
                            cachedData,
                            new TypeReference<List<Student>>() {}
                );
            }

        String sql = "SELECT * FROM student";
        List<Student> students = jdbcTemplate.query(sql, rowMapper);
        
        // Store data in redis-cache for 10 minutes
        redisTemplate.opsForValue().set(
                ALL_STUDENTS_KEY,
                objectMapper.writeValueAsString(students),
                Duration.ofMinutes(10)
        );

        return students;

        } catch (RuntimeException e) {
            throw new RuntimeException("Error fetching students", e);
        }
    }

    public Student findById(Long id) {

        String key = STUDENT_KEY + id;

        try {
            // check if the student is in the cache
            String cacheStudent = redisTemplate.opsForValue().get(key);

            if(cacheStudent != null){
                return objectMapper.readValue(cacheStudent, Student.class);
            }

            // If not in cache, fetch from database
            String sql = "SELECT * FROM student WHERE id = ?";
            Student student = jdbcTemplate.queryForObject(sql, rowMapper, id);

            // Store the student in the cache for 10 minutes
            redisTemplate.opsForValue().set(
                    key,
                    objectMapper.writeValueAsString(student),
                    Duration.ofMinutes(10)
            );
            return student;
        } catch (EmptyResultDataAccessException e) {
            return null;

        } catch (RuntimeException e) {
            throw new RuntimeException("Error fetching student", e);
        }
    }

    public int update(Student student) {

        try {
        String sql = """
                UPDATE student
                SET name = ?, email = ?, age = ?
                WHERE id = ?""";

        int rowsAffected = jdbcTemplate.update(sql,
                                    student.getName(),
                                    student.getEmail(),
                                    student.getAge(),
                                    student.getId());
        if (rowsAffected > 0) {
            redisTemplate.delete(STUDENT_KEY + student.getId());
            redisTemplate.delete(ALL_STUDENTS_KEY);
        }
        return rowsAffected;

        } catch (RuntimeException e) {
            throw new RuntimeException("Error updating student", e);
        }
    }

    public int deleteById(Long id) {
        String sql = "DELETE FROM student WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        if (rowsAffected > 0) {
            redisTemplate.delete(STUDENT_KEY + id);
            redisTemplate.delete(ALL_STUDENTS_KEY);
        }
        return rowsAffected;
    }


    // Additional methods for email existence check and other queries can be added here.
    public boolean existsByEmail(String email) {

        String sql = """
            SELECT EXISTS (
                SELECT 1
                FROM student
                WHERE email = ?
            )
            """;

        Boolean exists = jdbcTemplate.queryForObject(
            sql,
            Boolean.class,
            email
        );

        return Boolean.TRUE.equals(exists);
    }
}
