SET NAMES utf8mb4;
SET time_zone = '+00:00';

ALTER TABLE member
  ADD COLUMN academic_no VARCHAR(64) NULL AFTER system_no,
  ADD UNIQUE KEY uk_member_academic_no (academic_no);
