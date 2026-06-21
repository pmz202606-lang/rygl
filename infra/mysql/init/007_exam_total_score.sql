SET NAMES utf8mb4;
SET time_zone = '+00:00';

ALTER TABLE member_basic_profile
  ADD COLUMN exam_total_score DECIMAL(6,2) NULL AFTER exam_first_choice_program;
