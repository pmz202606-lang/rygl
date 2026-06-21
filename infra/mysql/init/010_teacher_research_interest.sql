SET NAMES utf8mb4;
SET time_zone = '+00:00';

ALTER TABLE teacher_profile
  ADD COLUMN research_interest VARCHAR(500) NULL AFTER title;
