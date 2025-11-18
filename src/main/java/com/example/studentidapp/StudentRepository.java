package com.example.studentidapp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class StudentRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private RowMapper<Student> studentRowMapper = new RowMapper<Student>() {
        @Override
        public Student mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Student(
                rs.getInt("id"),
                rs.getString("student_no"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("photo_path"),
                rs.getTimestamp("created_at")
            );
        }
    };

    public Optional<Student> findByEmail(String email) {
        String sql = "SELECT * FROM students WHERE email = ?";
        try {
            Student student = jdbcTemplate.queryForObject(sql, studentRowMapper, email);
            return Optional.of(student);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public Optional<Student> findById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try {
            Student student = jdbcTemplate.queryForObject(sql, studentRowMapper, id);
            return Optional.of(student);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public int save(Student student) {
        String sql = "INSERT INTO students (student_no, full_name, email, password_hash, photo_path) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
            student.getStudentNo(),
            student.getFullName(),
            student.getEmail(),
            student.getPasswordHash(),
            student.getPhotoPath()
        );
        // Get the generated ID
        String idSql = "SELECT LAST_INSERT_ID()";
        return jdbcTemplate.queryForObject(idSql, Integer.class);
    }
}
