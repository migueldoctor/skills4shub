-- V007__uc001_test_data.sql
-- Test data for UC-001: Browse Skills Catalog

-- Insert a test user (author)
INSERT INTO "USER" (id, email, password, first_name, last_name, role, created_at, updated_at)
VALUES (99999, 'test.author@example.com', '$2a$10$dummy', 'Test', 'Author', 'MEMBER', NOW(), NOW());

-- Insert test skills with PENDING and VERIFIED status
INSERT INTO SKILL (id, title, description, author_id, file_path, verification_status, created_at, updated_at)
VALUES (99999, 'Data Analysis', 'Learn to analyze scientific data using modern techniques',
        99999, '/skills/data-analysis', 'VERIFIED', NOW(), NOW());

INSERT INTO SKILL (id, title, description, author_id, file_path, verification_status, created_at, updated_at)
VALUES (99998, 'Machine Learning Basics', 'Introduction to machine learning concepts',
        99999, '/skills/ml-basics', 'PENDING', NOW(), NOW());
