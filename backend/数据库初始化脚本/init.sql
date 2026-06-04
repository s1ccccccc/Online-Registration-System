CREATE DATABASE IF NOT EXISTS online_registration_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE online_registration_system;

DROP TABLE IF EXISTS appointments;
DROP TABLE IF EXISTS schedule_slots;
DROP TABLE IF EXISTS doctors;
DROP TABLE IF EXISTS departments;
DROP TABLE IF EXISTS patients;
DROP TABLE IF EXISTS auth_sessions;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    phone VARCHAR(20) UNIQUE,
    email VARCHAR(120) UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT chk_user_account CHECK (phone IS NOT NULL OR email IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE auth_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    token VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_auth_sessions_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_auth_sessions_token ON auth_sessions(token);

CREATE TABLE patients (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    id_card_no VARCHAR(18) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_patients_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_patients_user ON patients(user_id);

CREATE TABLE departments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(60) NOT NULL UNIQUE,
    description VARCHAR(300) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE doctors (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    department_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    title VARCHAR(50) NOT NULL,
    specialty VARCHAR(200) NOT NULL,
    profile VARCHAR(500) NOT NULL,
    CONSTRAINT fk_doctors_department FOREIGN KEY (department_id) REFERENCES departments(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_doctors_department ON doctors(department_id);

CREATE TABLE schedule_slots (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doctor_id BIGINT NOT NULL,
    work_date DATE NOT NULL,
    period VARCHAR(10) NOT NULL,
    total_quota INT NOT NULL,
    available_quota INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    version BIGINT,
    CONSTRAINT fk_schedule_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id),
    CONSTRAINT uk_schedule_doctor_date_period UNIQUE (doctor_id, work_date, period),
    CONSTRAINT chk_schedule_period CHECK (period IN ('AM', 'PM')),
    CONSTRAINT chk_schedule_status CHECK (status IN ('AVAILABLE', 'FULL', 'SUSPENDED')),
    CONSTRAINT chk_schedule_quota CHECK (total_quota >= 0 AND available_quota >= 0 AND available_quota <= total_quota)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_schedule_doctor_date ON schedule_slots(doctor_id, work_date);
CREATE INDEX idx_schedule_date_status ON schedule_slots(work_date, status);

CREATE TABLE appointments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    appointment_no VARCHAR(32) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    department_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    schedule_slot_id BIGINT NOT NULL,
    visit_date DATE NOT NULL,
    period VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    cancelled_at DATETIME(6),
    CONSTRAINT fk_appointments_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT fk_appointments_department FOREIGN KEY (department_id) REFERENCES departments(id),
    CONSTRAINT fk_appointments_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id),
    CONSTRAINT fk_appointments_schedule FOREIGN KEY (schedule_slot_id) REFERENCES schedule_slots(id),
    CONSTRAINT chk_appointment_period CHECK (period IN ('AM', 'PM')),
    CONSTRAINT chk_appointment_status CHECK (status IN ('PENDING', 'CANCELLED', 'COMPLETED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE UNIQUE INDEX idx_appointments_no ON appointments(appointment_no);
CREATE INDEX idx_appointments_user ON appointments(user_id, created_at);
CREATE INDEX idx_appointments_patient_day ON appointments(patient_id, department_id, visit_date, status);

INSERT INTO departments (id, name, description, sort_order) VALUES
(1, '内科', '常见内科疾病、慢病管理、呼吸与消化系统初诊。', 1),
(2, '外科', '普通外科、创伤处理、术前术后咨询。', 2),
(3, '儿科', '儿童发热、咳嗽、腹泻、生长发育咨询。', 3),
(4, '妇产科', '妇科常见病、孕产检查与咨询。', 4),
(5, '口腔科', '牙体牙髓、口腔修复、牙周基础诊疗。', 5);

INSERT INTO doctors (id, department_id, name, title, specialty, profile) VALUES
(1, 1, '张明', '主任医师', '高血压、糖尿病、慢性咳嗽', '从事内科临床工作二十年，擅长慢病综合管理。'),
(2, 1, '李华', '副主任医师', '胃炎、肠易激综合征、消化不良', '长期负责消化内科门诊，重视规范化诊疗。'),
(3, 2, '王强', '主任医师', '甲状腺、乳腺、胆囊疾病', '普通外科专家，擅长围手术期风险评估。'),
(4, 2, '赵磊', '主治医师', '创伤清创、体表肿物、腹股沟疝', '有丰富门急诊外科处置经验。'),
(5, 3, '陈静', '主任医师', '儿童呼吸道感染、哮喘、过敏', '儿科临床经验丰富，关注儿童用药安全。'),
(6, 3, '孙悦', '副主任医师', '儿童消化、腹泻、营养评估', '擅长儿童常见病和生长发育指导。'),
(7, 4, '周敏', '主任医师', '孕期保健、妇科炎症、月经异常', '长期从事妇产科门诊及孕产期管理。'),
(8, 4, '吴芳', '副主任医师', '围产保健、宫颈疾病筛查', '擅长妇科常见病规范诊治。'),
(9, 5, '郑涛', '主任医师', '牙体牙髓、牙周病、口腔修复', '口腔综合诊疗经验丰富。'),
(10, 5, '刘洋', '主治医师', '龋齿、拔牙、口腔基础治疗', '擅长口腔常见病诊疗和患者宣教。');

INSERT INTO schedule_slots (doctor_id, work_date, period, total_quota, available_quota, status, version)
SELECT d.id,
       DATE_ADD(CURDATE(), INTERVAL days.n DAY),
       periods.period,
       CASE WHEN periods.period = 'AM' THEN 15 ELSE 12 END,
       CASE WHEN periods.period = 'AM' THEN 15 ELSE 12 END,
       'AVAILABLE',
       0
FROM doctors d
JOIN (
    SELECT 1 AS n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7
) days
JOIN (
    SELECT 'AM' AS period UNION ALL SELECT 'PM'
) periods;

UPDATE schedule_slots
SET available_quota = 0, status = 'SUSPENDED'
WHERE doctor_id = 1 AND work_date = DATE_ADD(CURDATE(), INTERVAL 2 DAY) AND period = 'PM';
