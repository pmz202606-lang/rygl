SET NAMES utf8mb4;
SET time_zone = '+00:00';

ALTER TABLE research_direction
  ADD COLUMN leader_type VARCHAR(20) NOT NULL DEFAULT 'RESEARCH' AFTER leader_member_id,
  ADD CONSTRAINT chk_direction_leader_type CHECK (leader_type IN ('RESEARCH','BUSINESS'));
