CREATE DATABASE IF NOT EXISTS student_academic_records;
USE student_academic_records;

CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    roll_number VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    gender VARCHAR(20),
    dob VARCHAR(20),
    email VARCHAR(120),
    phone VARCHAR(30),
    address VARCHAR(500),
    course VARCHAR(100),
    department VARCHAR(100)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS subject_attendance (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    subject VARCHAR(100) NOT NULL,
    total_classes INT NOT NULL DEFAULT 0,
    classes_attended INT NOT NULL DEFAULT 0,
    UNIQUE KEY uq_student_subject(student_id, subject),
    CONSTRAINT fk_subject_attendance_student
        FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT chk_subject_attendance_counts
        CHECK (total_classes >= 0 AND classes_attended >= 0
               AND classes_attended <= total_classes)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS marks (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    subject VARCHAR(100) NOT NULL,
    exam_name VARCHAR(100) NOT NULL,
    score DECIMAL(7,2) NOT NULL,
    max_score DECIMAL(7,2) NOT NULL,
    CONSTRAINT fk_marks_student
        FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
) ENGINE=InnoDB;
