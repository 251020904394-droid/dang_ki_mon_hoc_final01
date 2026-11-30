-- DATABASE: course_registration
-- MySQL 8.0+
CREATE DATABASE IF NOT EXISTS course_registration
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE course_registration;

CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(20) PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    class_name VARCHAR(50),
    major VARCHAR(120),
    min_credits INT NOT NULL DEFAULT 0,
    max_credits INT NOT NULL DEFAULT 16,
    CHECK (min_credits >= 0 AND max_credits >= min_credits)
);

CREATE TABLE IF NOT EXISTS courses (
    course_code VARCHAR(20) PRIMARY KEY,
    course_name VARCHAR(200) NOT NULL,
    credits INT NOT NULL,
    lecturer_name VARCHAR(120),
    max_students INT NOT NULL,
    enrolled_count INT NOT NULL DEFAULT 0,
    course_type VARCHAR(40) DEFAULT 'Lý thuyết',
    start_date DATE,
    end_date DATE,
    tuition_fee BIGINT NOT NULL DEFAULT 0 COMMENT 'Học phí toàn môn, đơn vị VND',
    CHECK (credits > 0),
    CHECK (max_students > 0),
    CHECK (enrolled_count >= 0 AND enrolled_count <= max_students),
    CHECK (tuition_fee >= 0)
);

CREATE TABLE IF NOT EXISTS registrations (
    registration_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    registered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('REGISTERED','CANCELLED') NOT NULL DEFAULT 'REGISTERED',
    CONSTRAINT fk_registration_student FOREIGN KEY (student_id)
      REFERENCES students(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_registration_course FOREIGN KEY (course_code)
      REFERENCES courses(course_code) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS invoices (
    invoice_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    invoice_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount BIGINT NOT NULL DEFAULT 0,
    status ENUM('UNPAID','PENDING','PAID','CANCELLED') NOT NULL DEFAULT 'UNPAID',
    CONSTRAINT fk_invoice_student FOREIGN KEY (student_id)
      REFERENCES students(student_id) ON DELETE CASCADE,
    CHECK (total_amount >= 0)
);

CREATE TABLE IF NOT EXISTS invoice_details (
    invoice_detail_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    course_name_snapshot VARCHAR(200) NOT NULL,
    credits INT NOT NULL,
    tuition_fee BIGINT NOT NULL,
    CONSTRAINT fk_detail_invoice FOREIGN KEY (invoice_id)
      REFERENCES invoices(invoice_id) ON DELETE CASCADE,
    CONSTRAINT fk_detail_course FOREIGN KEY (course_code)
      REFERENCES courses(course_code) ON DELETE RESTRICT,
    CHECK (credits > 0 AND tuition_fee >= 0)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    amount BIGINT NOT NULL,
    payment_method ENUM('BANK_TRANSFER','CASH','CARD','E_WALLET') NOT NULL,
    transaction_code VARCHAR(100) UNIQUE,
    paid_at TIMESTAMP NULL,
    status ENUM('PENDING','SUCCESS','FAILED','REFUNDED') NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_payment_invoice FOREIGN KEY (invoice_id)
      REFERENCES invoices(invoice_id) ON DELETE CASCADE,
    CHECK (amount > 0)
);

CREATE INDEX idx_registration_student ON registrations(student_id, status);
CREATE INDEX idx_invoice_status ON invoices(student_id, status);
CREATE INDEX idx_payment_status ON payments(status);

-- Mức học phí mặc định của dữ liệu mẫu: 350.000 VND / tín chỉ.
-- Khi thêm môn, tuition_fee = credits * 350000 nếu chưa nhập mức riêng.
INSERT INTO courses
(course_code, course_name, credits, lecturer_name, max_students, enrolled_count, course_type, start_date, end_date, tuition_fee)
VALUES
('INT101','Lập trình hướng đối tượng',3,'ThS. Nguyễn Văn A',40,10,'Lý thuyết','2026-09-28','2026-12-06',1050000),
('INT102','Cấu trúc dữ liệu và giải thuật',3,'TS. Trần Thị B',40,25,'Lý thuyết','2026-09-28','2026-12-06',1050000),
('INT103','Cơ sở dữ liệu',3,'ThS. Lê Văn C',35,20,'Lý thuyết','2026-09-28','2026-12-06',1050000),
('INT104','Mạng máy tính',3,'TS. Phạm Văn D',40,15,'Lý thuyết','2026-09-28','2026-12-06',1050000),
('MAT201','Toán rời rạc',2,'TS. Phạm Văn D',30,30,'Lý thuyết','2026-09-28','2026-11-29',700000),
('ENG101','Tiếng Anh 1',3,'ThS. Hoàng Thị E',45,44,'Lý thuyết','2026-09-28','2026-12-06',1050000),
('PHY101','Vật lý đại cương',3,'TS. Đỗ Văn F',40,5,'Thực hành','2026-09-28','2026-12-06',1050000),
('POL101','Pháp luật đại cương',2,'ThS. Vũ Thị G',80,60,'Lý thuyết','2026-09-21','2026-11-29',700000),
('INT201','Kỹ thuật số',3,'ThS. Bùi Văn H',40,20,'Lý thuyết','2026-09-21','2026-11-29',1050000)
ON DUPLICATE KEY UPDATE course_name=VALUES(course_name);

-- View tong hop hoc phi cac mon dang dang ky cua moi sinh vien.
CREATE OR REPLACE VIEW v_student_tuition AS
SELECT st.student_id, st.full_name,
       COUNT(r.registration_id) AS registered_courses,
       COALESCE(SUM(c.credits), 0) AS total_credits,
       COALESCE(SUM(c.tuition_fee), 0) AS total_tuition
FROM students st
LEFT JOIN registrations r
       ON r.student_id = st.student_id AND r.status = 'REGISTERED'
LEFT JOIN courses c ON c.course_code = r.course_code
GROUP BY st.student_id, st.full_name;

-- Truy van xem bang hoc phi:
-- SELECT * FROM v_student_tuition WHERE student_id = 'SV001';
