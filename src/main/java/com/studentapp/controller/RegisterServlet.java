package com.studentapp.controller;

import com.studentapp.dao.StudentDAO;
import com.studentapp.model.Student;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {
    private StudentDAO studentDAO;
    
    @Override
    public void init() throws ServletException {
        studentDAO = new StudentDAO();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Show registration form
        request.getRequestDispatcher("/views/register.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String yearStr = request.getParameter("year");
        
        // Store form data in request attributes for re-population
        request.setAttribute("name", name != null ? name : "");
        request.setAttribute("email", email != null ? email : "");
        request.setAttribute("year", yearStr != null ? yearStr : "");
        
        // Validation
        StringBuilder errors = new StringBuilder();
        
        if (name == null || name.trim().isEmpty()) {
            errors.append("Name is required.<br>");
        } else if (name.trim().length() < 2) {
            errors.append("Name must be at least 2 characters.<br>");
        }
        
        if (email == null || email.trim().isEmpty()) {
            errors.append("Email is required.<br>");
        } else if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            errors.append("Invalid email format.<br>");
        } else if (studentDAO.emailExists(email)) {
            errors.append("Email already exists.<br>");
        }
        
        int year = 0;
        if (yearStr == null || yearStr.trim().isEmpty()) {
            errors.append("Year is required.<br>");
        } else {
            try {
                year = Integer.parseInt(yearStr);
                if (year < 1 || year > 5) {
                    errors.append("Year must be between 1 and 5.<br>");
                }
            } catch (NumberFormatException e) {
                errors.append("Year must be a number between 1 and 5.<br>");
            }
        }
        
        // If validation errors, return to form
        if (errors.length() > 0) {
            request.setAttribute("error", errors.toString());
            request.getRequestDispatcher("/views/register.jsp").forward(request, response);
            return;
        }
        
        // Create and save student
        Student student = new Student(name.trim(), email.trim(), year);
        try {
            boolean success = studentDAO.addStudent(student);
            
            if (success) {
                // Set success message in session
                HttpSession session = request.getSession();
                session.setAttribute("success", "Student registered successfully!");
                
                // Redirect to student list
                response.sendRedirect(request.getContextPath() + "/students");
                return;
            } else {
                request.setAttribute("error", "Registration failed. Please try again.");
            }
        } catch (RuntimeException e) {
            request.setAttribute("error", e.getMessage());
        }
        
        // If we get here, there was an error
        request.getRequestDispatcher("/views/register.jsp").forward(request, response);
    }
}