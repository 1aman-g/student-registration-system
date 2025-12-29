-- Student Registration System Database Setup
-- Run this script in MySQL to create the database and table

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS student_db;
USE student_db;

-- Drop table if it exists (for clean setup)
DROP TABLE IF EXISTS students;

-- Create students table
CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    year INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create index for faster email lookups
CREATE INDEX idx_email ON students(email);

-- Insert sample data (optional)
INSERT INTO students (name, email, year) VALUES
(' A B', 'A.B@gmail.com', 2),
('C D', 'C.D@gmail.com', 3),
('E F', 'E.F@gmail.com', 1),
('G H', 'G.H@gmail.com', 4),
('I J', 'I.J@gmail.com', 2);

SELECT * FROM students;