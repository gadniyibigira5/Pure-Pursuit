-- ============================================
-- STUDENT MANAGEMENT SYSTEM - COMPLETE DATABASE
-- Generated from your final code files
-- ============================================

-- Drop existing database if it exists
DROP DATABASE IF EXISTS student_management;

-- Create fresh database
CREATE DATABASE student_management;
USE student_management;

-- ============================================
-- TABLE 1: users (from LoginForm.java)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    email VARCHAR(100),
    role VARCHAR(20) DEFAULT 'admin',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default admin user
INSERT INTO users (username, password, full_name, email, role) 
VALUES ('admin', 'admin123', 'System Administrator', 'admin@school.com', 'admin')
ON DUPLICATE KEY UPDATE id=id;

-- ============================================
-- TABLE 2: students (from RegisterStudent.java, UpdateStudent.java)
-- ============================================
CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(20) PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    gender VARCHAR(10),
    dob DATE,
    class VARCHAR(20),
    address TEXT,
    phone VARCHAR(20),
    email VARCHAR(100),
    parent_name VARCHAR(100),
    parent_phone VARCHAR(20),
    status VARCHAR(20) DEFAULT 'Active',
    photo LONGBLOB,
    academic_year VARCHAR(10) DEFAULT '2026',
    transfer_type VARCHAR(20) DEFAULT 'none',
    previous_school VARCHAR(200),
    previous_school_contact VARCHAR(100),
    previous_school_email VARCHAR(100),
    transfer_date DATE,
    transfer_reason TEXT,
    transfer_status VARCHAR(20) DEFAULT 'pending',
    country VARCHAR(100),
    previous_student_id VARCHAR(50)
);

-- ============================================
-- TABLE 3: marks (from MarksEntry.java)
-- ============================================
CREATE TABLE IF NOT EXISTS marks (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(20),
    subject VARCHAR(50) NOT NULL,
    marks_obtained INT CHECK (marks_obtained BETWEEN 0 AND 100),
    term VARCHAR(20) DEFAULT 'Term 1',
    teacher_comment TEXT,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- ============================================
-- TABLE 4: activities (from Dashboard.java)
-- ============================================
CREATE TABLE IF NOT EXISTS activities (
    id INT PRIMARY KEY AUTO_INCREMENT,
    activity_type VARCHAR(50),
    activity_message VARCHAR(255),
    student_id VARCHAR(20),
    student_name VARCHAR(100),
    student_photo LONGBLOB,
    activity_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- TABLE 5: transfer_requests (from IncomingTransferDialog.java, TransferInbox.java)
-- ============================================
CREATE TABLE IF NOT EXISTS transfer_requests (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    student_id VARCHAR(20) NOT NULL,
    previous_school VARCHAR(200) NOT NULL,
    previous_school_contact VARCHAR(100),
    previous_school_email VARCHAR(100) NOT NULL,
    transfer_date DATE,
    transfer_reason TEXT,
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'pending',
    notes TEXT
);

-- ============================================
-- TABLE 6: settings (from LanguageManager.java, ThemeManager.java)
-- ============================================
CREATE TABLE IF NOT EXISTS settings (
    id INT PRIMARY KEY AUTO_INCREMENT,
    setting_key VARCHAR(50) UNIQUE NOT NULL,
    setting_value VARCHAR(100)
);

-- Insert default settings
INSERT INTO settings (setting_key, setting_value) VALUES 
('app_theme', 'default'),
('app_language', 'english')
ON DUPLICATE KEY UPDATE setting_key=setting_key;

-- ============================================
-- TABLE 7: report_cards (from ReportCardDialog.java)
-- ============================================
CREATE TABLE IF NOT EXISTS report_cards (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(20),
    term VARCHAR(20) NOT NULL,
    academic_year VARCHAR(10),
    total_marks INT,
    average DOUBLE,
    grade VARCHAR(2),
    rank INT,
    teacher_comment TEXT,
    generated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- ============================================
-- VERIFY ALL TABLES
-- ============================================
SHOW TABLES;

-- Expected output: 7 tables
-- activities, marks, report_cards, settings, students, transfer_requests, users