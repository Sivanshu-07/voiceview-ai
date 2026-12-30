-- VoiceView AI - Normalized MySQL 8+ Database Schema
-- Mirrors JPA entities under com.voiceviewai.entity

CREATE DATABASE IF NOT EXISTS voiceview_ai
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE voiceview_ai;

-- 1. Users
CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  target_role VARCHAR(40) NULL,
  experience_level VARCHAR(30) NULL,
  bio VARCHAR(500) NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uk_users_email UNIQUE (email),
  INDEX idx_users_email (email)
) ENGINE=InnoDB;

-- 2. Resumes
CREATE TABLE IF NOT EXISTS resumes (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  original_filename VARCHAR(255) NOT NULL,
  stored_file_path VARCHAR(500) NOT NULL,
  content_type VARCHAR(100) NOT NULL,
  file_size_bytes BIGINT NOT NULL,
  extracted_text LONGTEXT NOT NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  INDEX idx_resumes_user_id (user_id),
  CONSTRAINT fk_resumes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. Resume Analyses (1:1 with resumes)
CREATE TABLE IF NOT EXISTS resume_analyses (
  id BIGINT NOT NULL AUTO_INCREMENT,
  resume_id BIGINT NOT NULL,
  overall_score INT NOT NULL,
  technical_skills_json JSON NULL,
  programming_languages_json JSON NULL,
  frameworks_json JSON NULL,
  projects_summary TEXT NULL,
  education_summary TEXT NULL,
  experience_summary TEXT NULL,
  strengths_json JSON NULL,
  weaknesses_json JSON NULL,
  missing_keywords_json JSON NULL,
  improvement_suggestions_json JSON NULL,
  analyzed_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uk_resume_analyses_resume_id UNIQUE (resume_id),
  CONSTRAINT fk_resume_analyses_resume FOREIGN KEY (resume_id) REFERENCES resumes (id) ON DELETE CASCADE,
  CONSTRAINT chk_resume_overall_score CHECK (overall_score BETWEEN 0 AND 100)
) ENGINE=InnoDB;

-- 4. Interviews
CREATE TABLE IF NOT EXISTS interviews (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  resume_id BIGINT NULL,
  job_role VARCHAR(40) NOT NULL,
  experience_level VARCHAR(30) NOT NULL,
  status VARCHAR(25) NOT NULL DEFAULT 'IN_PROGRESS',
  total_questions INT NOT NULL DEFAULT 5,
  overall_score INT NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  completed_at TIMESTAMP(6) NULL,
  PRIMARY KEY (id),
  INDEX idx_interviews_user_id (user_id),
  INDEX idx_interviews_user_status (user_id, status),
  INDEX idx_interviews_created_at (created_at),
  CONSTRAINT fk_interviews_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_interviews_resume FOREIGN KEY (resume_id) REFERENCES resumes (id) ON DELETE SET NULL,
  CONSTRAINT chk_interviews_overall_score CHECK (overall_score IS NULL OR overall_score BETWEEN 0 AND 100)
) ENGINE=InnoDB;

-- 5. Interview Questions
CREATE TABLE IF NOT EXISTS interview_questions (
  id BIGINT NOT NULL AUTO_INCREMENT,
  interview_id BIGINT NOT NULL,
  question_order INT NOT NULL,
  question_text TEXT NOT NULL,
  topic VARCHAR(120) NULL,
  difficulty VARCHAR(30) NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  INDEX idx_questions_interview_id (interview_id),
  CONSTRAINT uk_interview_question_order UNIQUE (interview_id, question_order),
  CONSTRAINT fk_questions_interview FOREIGN KEY (interview_id) REFERENCES interviews (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6. Interview Answers (1:1 with interview_questions)
CREATE TABLE IF NOT EXISTS interview_answers (
  id BIGINT NOT NULL AUTO_INCREMENT,
  question_id BIGINT NOT NULL,
  audio_original_filename VARCHAR(255) NULL,
  audio_duration_seconds DOUBLE NULL,
  transcribed_text LONGTEXT NOT NULL,
  technical_accuracy_score INT NULL,
  relevance_score INT NULL,
  completeness_score INT NULL,
  clarity_score INT NULL,
  topic_understanding_score INT NULL,
  question_score INT NULL,
  feedback TEXT NULL,
  submitted_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  evaluated_at TIMESTAMP(6) NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_answers_question_id UNIQUE (question_id),
  CONSTRAINT fk_answers_question FOREIGN KEY (question_id) REFERENCES interview_questions (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. Interview Evaluations (1:1 with interviews)
CREATE TABLE IF NOT EXISTS interview_evaluations (
  id BIGINT NOT NULL AUTO_INCREMENT,
  interview_id BIGINT NOT NULL,
  overall_score INT NOT NULL,
  technical_knowledge_assessment TEXT NULL,
  answer_quality_summary TEXT NULL,
  strengths_json JSON NULL,
  weaknesses_json JSON NULL,
  areas_for_improvement_json JSON NULL,
  recommended_topics_json JSON NULL,
  personalized_suggestions_json JSON NULL,
  overall_summary TEXT NULL,
  evaluated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uk_evaluations_interview_id UNIQUE (interview_id),
  CONSTRAINT fk_evaluations_interview FOREIGN KEY (interview_id) REFERENCES interviews (id) ON DELETE CASCADE,
  CONSTRAINT chk_evaluations_overall_score CHECK (overall_score BETWEEN 0 AND 100)
) ENGINE=InnoDB;

-- 8. Skill Gap Reports
CREATE TABLE IF NOT EXISTS skill_gap_reports (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  resume_id BIGINT NOT NULL,
  target_job_role VARCHAR(40) NOT NULL,
  experience_level VARCHAR(30) NOT NULL,
  match_percentage INT NULL,
  existing_skills_json JSON NULL,
  missing_skills_json JSON NULL,
  skills_to_improve_json JSON NULL,
  recommended_technologies_json JSON NULL,
  learning_roadmap_json JSON NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  INDEX idx_skill_gap_user_id (user_id),
  INDEX idx_skill_gap_resume_id (resume_id),
  CONSTRAINT fk_skill_gap_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_skill_gap_resume FOREIGN KEY (resume_id) REFERENCES resumes (id) ON DELETE CASCADE
) ENGINE=InnoDB;
