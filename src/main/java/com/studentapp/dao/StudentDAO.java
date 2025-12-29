package com.studentapp.dao;

import com.studentapp.model.Student;
import com.studentapp.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class StudentDAO {
    private static final Logger logger = Logger.getLogger(StudentDAO.class.getName());
    
    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (name, email, year) VALUES (?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.setInt(3, student.getYear());
            
            int rowsInserted = pstmt.executeUpdate();
            logger.info(rowsInserted + " student(s) inserted");
            return rowsInserted > 0;
            
        } catch (SQLException e) {
            logger.severe("Error adding student: " + e.getMessage());
            // Check if it's a duplicate email error
            if (e.getMessage().contains("Duplicate entry")) {
                throw new RuntimeException("Email already exists: " + student.getEmail());
            }
            return false;
        }
    }
    
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY id DESC";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Student student = new Student();
                student.setId(rs.getInt("id"));
                student.setName(rs.getString("name"));
                student.setEmail(rs.getString("email"));
                student.setYear(rs.getInt("year"));
                students.add(student);
            }
            
            logger.info("Retrieved " + students.size() + " students");
            
        } catch (SQLException e) {
            logger.severe("Error retrieving students: " + e.getMessage());
        }
        
        return students;
    }
    
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM students WHERE email = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            logger.severe("Error checking email: " + e.getMessage());
        }
        
        return false;
    }
}