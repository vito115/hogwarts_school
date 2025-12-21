-- liquibase formatted sql

-- changeset david:1
CREATE INDEX idx_student_name ON Student (name);
CREATE INDEX idx_faculty_name_color ON Faculty (name, color);

