-- Extra tables used by the Data Structures program.
-- You do NOT have to run this file: the Java program creates them automatically on start.
-- (Import iron_gym/database.sql first, it creates the database and the registrations table.)
USE iron_gym;

-- Review Queue: a registration that the admin already called is saved here (dequeue)
CREATE TABLE IF NOT EXISTS member_reviews (
    registration_id INT UNSIGNED PRIMARY KEY,
    reviewed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (registration_id) REFERENCES registrations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Attendance list (Doubly Linked List): one row for every check-in
CREATE TABLE IF NOT EXISTS attendance (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    registration_id INT UNSIGNED NOT NULL,
    check_in TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_check_in (check_in),
    FOREIGN KEY (registration_id) REFERENCES registrations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
