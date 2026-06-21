SET NAMES utf8mb4;
SET time_zone = '+00:00';

ALTER TABLE member_basic_profile
  ADD COLUMN is_fresh_graduate TINYINT(1) NULL AFTER life_plan,
  ADD COLUMN work_experience VARCHAR(2000) NULL AFTER is_fresh_graduate;
