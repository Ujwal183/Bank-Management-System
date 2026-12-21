-- Classroom Funds schema (MySQL 8+).
-- Hibernate creates/updates these structures on first application start.
-- The application stores simulated funds only. No payment data is stored.

CREATE DATABASE IF NOT EXISTS classroom_funds
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE classroom_funds;

CREATE TABLE IF NOT EXISTS classrooms (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  code VARCHAR(30) NOT NULL UNIQUE,
  starting_budget DECIMAL(13,2) NOT NULL DEFAULT 0.00,
  created_at TIMESTAMP(6) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS app_users (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(60) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(120) NOT NULL,
  role VARCHAR(30) NOT NULL,
  classroom_id BIGINT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP(6) NOT NULL,
  CONSTRAINT fk_user_classroom FOREIGN KEY (classroom_id) REFERENCES classrooms(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS category_budgets (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  classroom_id BIGINT NOT NULL,
  name VARCHAR(60) NOT NULL,
  limit_amount DECIMAL(13,2) NOT NULL,
  CONSTRAINT uq_category_class_name UNIQUE (classroom_id, name),
  CONSTRAINT fk_category_classroom FOREIGN KEY (classroom_id) REFERENCES classrooms(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS expenses (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  classroom_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  amount DECIMAL(13,2) NOT NULL,
  reason VARCHAR(500) NOT NULL,
  receipt_path VARCHAR(255) NULL,
  status VARCHAR(20) NOT NULL,
  submitted_by_id BIGINT NOT NULL,
  reviewed_by_id BIGINT NULL,
  review_note VARCHAR(500) NULL,
  created_at TIMESTAMP(6) NOT NULL,
  reviewed_at TIMESTAMP(6) NULL,
  CONSTRAINT fk_expense_class FOREIGN KEY (classroom_id) REFERENCES classrooms(id),
  CONSTRAINT fk_expense_category FOREIGN KEY (category_id) REFERENCES category_budgets(id),
  CONSTRAINT fk_expense_submitter FOREIGN KEY (submitted_by_id) REFERENCES app_users(id),
  CONSTRAINT fk_expense_reviewer FOREIGN KEY (reviewed_by_id) REFERENCES app_users(id),
  INDEX idx_expense_class_date (classroom_id, created_at),
  INDEX idx_expense_class_status (classroom_id, status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ledger_entries (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  classroom_id BIGINT NOT NULL,
  type VARCHAR(30) NOT NULL,
  amount DECIMAL(13,2) NOT NULL,
  description VARCHAR(500) NOT NULL,
  recorded_by_id BIGINT NOT NULL,
  expense_id BIGINT NULL UNIQUE,
  created_at TIMESTAMP(6) NOT NULL,
  CONSTRAINT fk_ledger_class FOREIGN KEY (classroom_id) REFERENCES classrooms(id),
  CONSTRAINT fk_ledger_actor FOREIGN KEY (recorded_by_id) REFERENCES app_users(id),
  CONSTRAINT fk_ledger_expense FOREIGN KEY (expense_id) REFERENCES expenses(id),
  INDEX idx_ledger_class_date (classroom_id, created_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS audit_events (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  actor_id BIGINT NULL,
  action VARCHAR(60) NOT NULL,
  entity_type VARCHAR(80) NOT NULL,
  entity_id VARCHAR(80) NULL,
  details VARCHAR(1000) NOT NULL,
  created_at TIMESTAMP(6) NOT NULL,
  CONSTRAINT fk_audit_actor FOREIGN KEY (actor_id) REFERENCES app_users(id),
  INDEX idx_audit_created (created_at)
) ENGINE=InnoDB;
