-- AI Resume Analyzer & Career Recommendation System (CSE4104-7E-T08)
CREATE DATABASE IF NOT EXISTS resume_analyzer CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE resume_analyzer;

CREATE TABLE users (
  user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  user_type VARCHAR(10) NOT NULL DEFAULT 'USER',
  education_level VARCHAR(50),
  interests VARCHAR(255),
  preferred_roles VARCHAR(255),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_user_type CHECK (user_type IN ('USER','ADMIN'))
);

CREATE TABLE resume (
  resume_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  file_name VARCHAR(255) NOT NULL,
  file_path VARCHAR(500) NOT NULL,
  extracted_text LONGTEXT,
  uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_resume_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE job_role (
  role_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_title VARCHAR(100) NOT NULL UNIQUE,
  description TEXT,
  industry VARCHAR(100)
);

CREATE TABLE skill (
  skill_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  skill_name VARCHAR(100) NOT NULL UNIQUE,
  category VARCHAR(50)
);

-- M:N junction tables
CREATE TABLE role_skill (
  role_id BIGINT NOT NULL,
  skill_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, skill_id),
  FOREIGN KEY (role_id) REFERENCES job_role(role_id) ON DELETE CASCADE,
  FOREIGN KEY (skill_id) REFERENCES skill(skill_id) ON DELETE CASCADE
);

CREATE TABLE resume_skill (
  resume_id BIGINT NOT NULL,
  skill_id BIGINT NOT NULL,
  PRIMARY KEY (resume_id, skill_id),
  FOREIGN KEY (resume_id) REFERENCES resume(resume_id) ON DELETE CASCADE,
  FOREIGN KEY (skill_id) REFERENCES skill(skill_id) ON DELETE CASCADE
);

-- AI result tables (used from Week 9)
CREATE TABLE resume_feedback (
  feedback_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  resume_id BIGINT NOT NULL,
  overall_score INT CHECK (overall_score BETWEEN 0 AND 100),
  strengths TEXT, weaknesses TEXT, suggestions TEXT,
  generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (resume_id) REFERENCES resume(resume_id) ON DELETE CASCADE
);

CREATE TABLE skill_gap_analysis (
  analysis_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  resume_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  missing_skills TEXT,
  match_percentage DECIMAL(5,2) CHECK (match_percentage BETWEEN 0 AND 100),
  analysed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (resume_id) REFERENCES resume(resume_id) ON DELETE CASCADE,
  FOREIGN KEY (role_id) REFERENCES job_role(role_id) ON DELETE CASCADE
);

CREATE TABLE career_recommendation (
  recommendation_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  resume_id BIGINT NOT NULL,
  recommended_role VARCHAR(100) NOT NULL,
  match_score DECIMAL(5,2) CHECK (match_score BETWEEN 0 AND 100),
  reason TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (resume_id) REFERENCES resume(resume_id) ON DELETE CASCADE
);

-- Seed data
INSERT INTO skill (skill_name, category) VALUES
('Java','Programming'),('Spring Boot','Framework'),('MySQL','Database'),('REST API','Backend'),
('Docker','DevOps'),('Git','Tools'),('JUnit','Testing'),('HTML','Frontend'),('CSS','Frontend'),
('JavaScript','Frontend'),('React','Frontend'),('SQL','Database'),('Excel','Data'),('Python','Programming'),
('Data Analysis','Data'),('Pandas','Data'),('Linux','DevOps');

INSERT INTO job_role (role_title, description, industry) VALUES
('Backend Developer','Builds server-side logic, APIs and databases.','Software'),
('Frontend Developer','Builds user interfaces for web applications.','Software'),
('Full-Stack Developer','Works on both frontend and backend of web apps.','Software'),
('Data Analyst','Analyses data to find useful insights.','Data'),
('DevOps Engineer','Automates build, deployment and infrastructure.','Software');

INSERT INTO role_skill (role_id, skill_id)
SELECT r.role_id, s.skill_id FROM job_role r JOIN skill s ON
 (r.role_title='Backend Developer' AND s.skill_name IN ('Java','Spring Boot','MySQL','REST API','Docker','Git','JUnit')) OR
 (r.role_title='Frontend Developer' AND s.skill_name IN ('HTML','CSS','JavaScript','React','Git')) OR
 (r.role_title='Full-Stack Developer' AND s.skill_name IN ('Java','Spring Boot','MySQL','REST API','HTML','CSS','JavaScript','Git')) OR
 (r.role_title='Data Analyst' AND s.skill_name IN ('SQL','Excel','Python','Data Analysis','Pandas')) OR
 (r.role_title='DevOps Engineer' AND s.skill_name IN ('Docker','Linux','Git','Python'));
-- Admin account is created automatically by the app on first run (admin@resumeai.com / Admin@123)
