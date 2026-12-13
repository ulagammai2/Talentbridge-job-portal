-- ============================================================
--  TalentBridge Job Portal - MySQL Schema
-- ============================================================
CREATE DATABASE IF NOT EXISTS talentbridge;
USE talentbridge;

-- ADMIN
CREATE TABLE admin (
    admin_id      INT AUTO_INCREMENT PRIMARY KEY,
    admin_name    VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    phone_no      VARCHAR(20),
    role          VARCHAR(50)  DEFAULT 'admin',
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- RECRUITER
CREATE TABLE recruiter (
    recruiter_id  INT AUTO_INCREMENT PRIMARY KEY,
    recruiter_name VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    phone_no      VARCHAR(20),
    designation   VARCHAR(100),
    company_name  VARCHAR(150),
    company_email VARCHAR(150),
    address       TEXT,
    status        ENUM('pending','active','suspended') DEFAULT 'pending',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- JOB_SEEKERS
CREATE TABLE job_seekers (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    phone_no      VARCHAR(20),
    education     VARCHAR(200),
    experience    VARCHAR(200),
    skills        TEXT,
    resume_link   VARCHAR(500),
    status        ENUM('active','suspended') DEFAULT 'active',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- LOGIN (tracks login sessions / type)
CREATE TABLE login (
    login_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT,
    email         VARCHAR(150) NOT NULL,
    password      VARCHAR(255) NOT NULL,
    type          ENUM('admin','recruiter','jobseeker') NOT NULL,
    last_login    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- JOB_LISTINGS
CREATE TABLE job_listings (
    job_id        INT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id  INT NOT NULL,
    title         VARCHAR(200) NOT NULL,
    company_name  VARCHAR(150),
    company_email VARCHAR(150),
    location      VARCHAR(200),
    salary        VARCHAR(100),
    job_type      ENUM('Full-time','Part-time','Contract','Internship') DEFAULT 'Full-time',
    job_description TEXT,
    skills_required TEXT,
    is_active     BOOLEAN DEFAULT TRUE,
    posted_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (recruiter_id) REFERENCES recruiter(recruiter_id) ON DELETE CASCADE
);

-- APPLICATION
CREATE TABLE application (
    application_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT NOT NULL,
    job_id         INT NOT NULL,
    resume_link    VARCHAR(500),
    status         ENUM('Under Review','Accepted','Rejected','Withdrawn') DEFAULT 'Under Review',
    applied_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES job_seekers(user_id) ON DELETE CASCADE,
    FOREIGN KEY (job_id)  REFERENCES job_listings(job_id)  ON DELETE CASCADE
);

-- VERIFICATION (Admin verifies recruiters)
CREATE TABLE verification (
    verification_id   INT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id      INT NOT NULL,
    admin_id          INT NOT NULL,
    license_id        VARCHAR(200),
    com_email         VARCHAR(150),
    com_website       VARCHAR(300),
    cin               VARCHAR(100),
    incorporation_date VARCHAR(50),
    company_status    VARCHAR(50),
    registered_office TEXT,
    director_details  TEXT,
    capital_details   TEXT,
    charges           TEXT,
    verification_status ENUM('pending','verified','rejected') DEFAULT 'pending',
    remarks           TEXT,
    verified_at       TIMESTAMP NULL,
    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (recruiter_id) REFERENCES recruiter(recruiter_id) ON DELETE CASCADE,
    FOREIGN KEY (admin_id)     REFERENCES admin(admin_id)
);

-- REPORT
CREATE TABLE report (
    report_id     INT AUTO_INCREMENT PRIMARY KEY,
    job_id        INT NOT NULL,
    user_id       INT NULL,
    recruiter_id  INT NULL,
    reported_user_id INT NULL,
    report_type   ENUM('job','resume') DEFAULT 'job',
    reason        VARCHAR(300),
    description   TEXT,
    status        ENUM('open','reviewed','dismissed') DEFAULT 'open',
    reported_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (job_id)  REFERENCES job_listings(job_id)  ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES job_seekers(user_id)  ON DELETE SET NULL,
    FOREIGN KEY (recruiter_id) REFERENCES recruiter(recruiter_id) ON DELETE SET NULL,
    FOREIGN KEY (reported_user_id) REFERENCES job_seekers(user_id) ON DELETE SET NULL
);

-- ── Seed Data ───────────────────────────────────────────────────────────────
-- Default admin (password: admin123 → stored as plain; use BCrypt in prod)
INSERT INTO admin (admin_name, email, password, phone_no, role)
VALUES ('Super Admin', 'admin@talentbridge.com', 'admin123', '+1-555-0001', 'admin');

-- Sample recruiters
INSERT INTO recruiter (recruiter_name, email, password, phone_no, designation, company_name, company_email, address, status)
VALUES
('Sarah Chen',    'sarah@novatech.io',   'rec123', '+1-555-0101', 'HR Lead',       'NovaTech',     'hr@novatech.io',    'San Francisco, CA', 'active'),
('Marcus Rivera', 'm.rivera@qedge.co',   'rec123', '+1-555-0202', 'Talent Partner','QuantumEdge',  'hr@qedge.co',       'Austin, TX',        'pending');

-- Verification entries
INSERT INTO verification (recruiter_id, admin_id, license_id, com_email, com_website, verification_status)
VALUES
(1, 1, 'LIC-NT-2024-001', 'hr@novatech.io',  'https://novatech.io',  'verified'),
(2, 1, 'LIC-QE-2024-002', 'hr@qedge.co',     'https://qedge.co',     'pending');

-- Sample job seeker
INSERT INTO job_seekers (full_name, email, password, phone_no, education, experience, skills, resume_link)
VALUES ('Alex Jordan', 'alex@gmail.com', 'seek123', '+1-555-0303', 'B.Sc. Computer Science', '4 years', 'React,Node.js,TypeScript', 'https://drive.google.com/resume');

-- Sample job listings
INSERT INTO job_listings (recruiter_id, title, company_name, company_email, location, salary, job_type, job_description, skills_required)
VALUES
(1, 'Senior Frontend Engineer', 'NovaTech',     'hr@novatech.io', 'Remote',         '$130k–$160k', 'Full-time', 'Build world-class UIs with React and TypeScript.',           'React,TypeScript,CSS'),
(1, 'Product Designer',         'NovaTech',     'hr@novatech.io', 'New York, NY',   '$100k–$130k', 'Full-time', 'Shape product experience from concept to pixel.',            'Figma,UX Research,Prototyping'),
(2, 'Backend Engineer (Go)',    'QuantumEdge',  'hr@qedge.co',   'Austin, TX',     '$120k–$150k', 'Full-time', 'Design scalable microservices in Go.',                       'Go,PostgreSQL,Docker'),
(2, 'Data Analyst',             'QuantumEdge',  'hr@qedge.co',   'Chicago, IL',    '$80k–$100k',  'Contract',  'Turn data into decisions with Python and SQL.',              'Python,SQL,Tableau');

-- Sample application
INSERT INTO application (user_id, job_id, resume_link, status)
VALUES (1, 1, 'https://drive.google.com/resume', 'Under Review');

show tables;
