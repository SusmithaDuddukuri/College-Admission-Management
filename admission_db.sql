-- College Admission Management - Sample MySQL dump
-- Task: JV-ED-005 | Data Alcott Systems
-- Import: mysql -u root -p admission_db < admission_db.sql

CREATE DATABASE IF NOT EXISTS admission_db;
USE admission_db;

-- Users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    phone VARCHAR(50),
    created_at DATETIME,
    enabled BOOLEAN DEFAULT TRUE
);

-- Courses
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    duration VARCHAR(50),
    total_seats INT,
    available_seats INT,
    fee DECIMAL(12,2),
    description VARCHAR(1000),
    eligibility VARCHAR(255)
);

-- Applications
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    dob DATE,
    gender VARCHAR(20),
    address VARCHAR(500),
    phone VARCHAR(50),
    email VARCHAR(255),
    qualification VARCHAR(255),
    percentage DOUBLE,
    extra_curricular DOUBLE,
    applied_at DATETIME,
    status VARCHAR(50),
    score DOUBLE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (course_id) REFERENCES courses(id)
);

-- Documents
CREATE TABLE IF NOT EXISTS documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    document_type VARCHAR(100) NOT NULL,
    file_url VARCHAR(500),
    file_name VARCHAR(255),
    uploaded_at DATETIME,
    verified BOOLEAN DEFAULT FALSE,
    verified_at DATETIME,
    remarks VARCHAR(500),
    FOREIGN KEY (application_id) REFERENCES applications(id)
);

-- Merit List
CREATE TABLE IF NOT EXISTS merit_list (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    rank INT,
    score DOUBLE,
    status VARCHAR(50),
    generated_at DATETIME,
    FOREIGN KEY (application_id) REFERENCES applications(id),
    FOREIGN KEY (course_id) REFERENCES courses(id)
);

-- Payments
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    amount DECIMAL(12,2),
    payment_method VARCHAR(50),
    transaction_id VARCHAR(100),
    status VARCHAR(50),
    paid_at DATETIME,
    receipt_url VARCHAR(500),
    FOREIGN KEY (application_id) REFERENCES applications(id)
);

-- Admission Letters
CREATE TABLE IF NOT EXISTS admission_letters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    letter_url VARCHAR(500),
    generated_at DATETIME,
    FOREIGN KEY (application_id) REFERENCES applications(id)
);

-- Waitlist
CREATE TABLE IF NOT EXISTS waitlist (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    rank INT,
    added_at DATETIME,
    FOREIGN KEY (application_id) REFERENCES applications(id),
    FOREIGN KEY (course_id) REFERENCES courses(id)
);

-- Scholarships
CREATE TABLE IF NOT EXISTS scholarships (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    eligibility VARCHAR(255),
    amount DECIMAL(12,2),
    deadline DATE
);

-- Application Notes
CREATE TABLE IF NOT EXISTS application_notes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    admin_id BIGINT,
    note VARCHAR(1000),
    created_at DATETIME,
    FOREIGN KEY (application_id) REFERENCES applications(id),
    FOREIGN KEY (admin_id) REFERENCES users(id)
);

-- Sample courses (passwords are BCrypt hashes - use the app DataInitializer for full seed)
INSERT INTO courses (name, code, duration, total_seats, available_seats, fee, description, eligibility) VALUES
('B.Tech Computer Science', 'BTCS', '4 Years', 50, 50, 125000, 'Undergraduate program in Computer Science and Engineering', '10+2 with PCM, minimum 60%'),
('BBA', 'BBA', '3 Years', 40, 40, 85000, 'Bachelor of Business Administration', '10+2 any stream, minimum 50%'),
('M.Sc Data Science', 'MSCDS', '2 Years', 30, 30, 150000, 'Postgraduate program in Data Science', 'Graduation in Science/Engineering, minimum 55%'),
('B.Com', 'BCOM', '3 Years', 60, 60, 55000, 'Bachelor of Commerce', '10+2 Commerce preferred'),
('B.Tech Electronics', 'BTEC', '4 Years', 40, 40, 120000, 'Undergraduate program in Electronics Engineering', '10+2 with PCM, minimum 60%'),
('MBA', 'MBA', '2 Years', 35, 35, 200000, 'Master of Business Administration', 'Graduation any stream, minimum 50%');

INSERT INTO scholarships (name, description, eligibility, amount, deadline) VALUES
('Merit Scholarship', 'For top 10% merit list candidates', 'Merit score >= 90', 25000, DATE_ADD(CURDATE(), INTERVAL 60 DAY)),
('Need-Based Aid', 'Financial assistance for economically weaker students', 'Family income < 3 LPA', 40000, DATE_ADD(CURDATE(), INTERVAL 30 DAY));

-- Note: Users and applications are seeded by Spring Boot DataInitializer on first run
-- with proper BCrypt password hashes. Run the application once to populate them.
