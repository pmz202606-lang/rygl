SET NAMES utf8mb4;
SET time_zone = '+00:00';

ALTER TABLE member_basic_profile
  ADD COLUMN exam_first_choice_program VARCHAR(150) NULL AFTER first_choice_school;
