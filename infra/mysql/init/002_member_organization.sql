SET NAMES utf8mb4;
SET time_zone = '+00:00';

CREATE TABLE IF NOT EXISTS research_direction (
  id BIGINT NOT NULL PRIMARY KEY, code VARCHAR(64) NOT NULL, name VARCHAR(100) NOT NULL,
  leader_member_id BIGINT NULL, description VARCHAR(500) NULL, status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL, updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_direction_code (code), KEY idx_direction_leader (leader_member_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS research_group (
  id BIGINT NOT NULL PRIMARY KEY, direction_id BIGINT NOT NULL, code VARCHAR(64) NOT NULL,
  name VARCHAR(100) NOT NULL, leader_member_id BIGINT NULL, description VARCHAR(500) NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL, updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_group_code (code), KEY idx_group_direction (direction_id, deleted),
  CONSTRAINT fk_group_direction FOREIGN KEY (direction_id) REFERENCES research_direction(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS member (
  id BIGINT NOT NULL PRIMARY KEY, system_no VARCHAR(32) NOT NULL, name VARCHAR(100) NOT NULL,
  gender VARCHAR(20) NOT NULL, avatar_file_id BIGINT NULL, member_type VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', direction_id BIGINT NULL, group_id BIGINT NULL,
  join_date DATE NOT NULL, leave_date DATE NULL, phone VARCHAR(30) NULL, email VARCHAR(150) NULL,
  address VARCHAR(500) NULL, remark VARCHAR(1000) NULL,
  id_card_ciphertext TEXT NULL, bank_card_ciphertext TEXT NULL,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL, updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_member_system_no (system_no), KEY idx_member_name (name, deleted),
  KEY idx_member_filter (member_type, status, direction_id, group_id, deleted),
  CONSTRAINT fk_member_direction FOREIGN KEY (direction_id) REFERENCES research_direction(id),
  CONSTRAINT fk_member_group FOREIGN KEY (group_id) REFERENCES research_group(id),
  CONSTRAINT chk_member_type CHECK (member_type IN ('MASTER','DOCTOR','TEACHER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE sys_user ADD CONSTRAINT fk_user_member FOREIGN KEY (member_id) REFERENCES member(id);

CREATE TABLE IF NOT EXISTS master_profile (
  member_id BIGINT NOT NULL PRIMARY KEY, undergraduate_school VARCHAR(150) NULL, undergraduate_major VARCHAR(150) NULL,
  exam_english DECIMAL(5,2) NULL, exam_politics DECIMAL(5,2) NULL, exam_math DECIMAL(5,2) NULL,
  exam_professional DECIMAL(5,2) NULL, cet4_score DECIMAL(5,2) NULL, cet6_score DECIMAL(5,2) NULL,
  hometown_address VARCHAR(500) NULL, father_name VARCHAR(100) NULL, father_phone_ciphertext TEXT NULL,
  mother_name VARCHAR(100) NULL, mother_phone_ciphertext TEXT NULL, research_interest VARCHAR(500) NULL,
  career_plan VARCHAR(30) NULL, plan_description VARCHAR(1000) NULL,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_by BIGINT NULL,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  CONSTRAINT fk_master_member FOREIGN KEY (member_id) REFERENCES member(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS doctor_profile (
  member_id BIGINT NOT NULL PRIMARY KEY, undergraduate_school VARCHAR(150) NULL, undergraduate_major VARCHAR(150) NULL,
  master_school VARCHAR(150) NULL, master_major VARCHAR(150) NULL, research_interest VARCHAR(500) NULL,
  career_plan VARCHAR(30) NULL, plan_description VARCHAR(1000) NULL,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_by BIGINT NULL,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  CONSTRAINT fk_doctor_member FOREIGN KEY (member_id) REFERENCES member(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS teacher_profile (
  member_id BIGINT NOT NULL PRIMARY KEY, title VARCHAR(100) NULL,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_by BIGINT NULL,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  CONSTRAINT fk_teacher_member FOREIGN KEY (member_id) REFERENCES member(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS member_org_assignment (
  id BIGINT NOT NULL PRIMARY KEY, member_id BIGINT NOT NULL, direction_id BIGINT NULL, group_id BIGINT NULL,
  responsibility VARCHAR(30) NOT NULL DEFAULT 'MEMBER', effective_from DATETIME(3) NOT NULL,
  effective_to DATETIME(3) NULL, reason VARCHAR(500) NOT NULL,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL, updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  KEY idx_assignment_member_current (member_id, effective_to, deleted),
  KEY idx_assignment_org_current (direction_id, group_id, effective_to, deleted),
  CONSTRAINT fk_assignment_member FOREIGN KEY (member_id) REFERENCES member(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS team_organization (
  id BIGINT NOT NULL PRIMARY KEY, name VARCHAR(100) NOT NULL, leader_member_id BIGINT NULL,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL, updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  version INT NOT NULL DEFAULT 0,
  CONSTRAINT fk_team_leader FOREIGN KEY (leader_member_id) REFERENCES member(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
INSERT IGNORE INTO team_organization(id,name) VALUES (1,'科研团队');

CREATE TABLE IF NOT EXISTS org_change_log (
  id BIGINT NOT NULL PRIMARY KEY, member_id BIGINT NOT NULL, before_summary VARCHAR(500) NULL,
  after_summary VARCHAR(500) NOT NULL, reason VARCHAR(500) NOT NULL, operator_user_id BIGINT NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  KEY idx_org_change_member_time (member_id, created_at),
  CONSTRAINT fk_org_change_member FOREIGN KEY (member_id) REFERENCES member(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS sensitive_access_log (
  id BIGINT NOT NULL PRIMARY KEY, operator_user_id BIGINT NOT NULL, member_id BIGINT NOT NULL,
  field_names VARCHAR(255) NOT NULL, reason VARCHAR(500) NOT NULL, ip_address VARCHAR(64) NOT NULL,
  result VARCHAR(20) NOT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  KEY idx_sensitive_operator_time (operator_user_id, created_at), KEY idx_sensitive_member_time (member_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT IGNORE INTO sys_permission(id,parent_id,code,name,type,path,method,sort_order) VALUES
 (2101,NULL,'member:read','查看成员','MENU','/members','GET',100),
 (2102,NULL,'member:create','新增成员','API','/api/v1/members','POST',101),
 (2103,NULL,'member:update','编辑成员','API','/api/v1/members/*','PUT',102),
 (2104,NULL,'member:delete','删除成员','API','/api/v1/members/*','DELETE',103),
 (2105,NULL,'member:archive','归档恢复成员','BUTTON',NULL,NULL,104),
 (2110,NULL,'organization:read','查看组织','MENU','/organization','GET',110),
 (2111,NULL,'organization:update','管理组织','API','/api/v1/organization/*','POST',111),
 (2112,NULL,'organization:assign','调整成员归属','API','/api/v1/members/*/assignment','PUT',112);

INSERT IGNORE INTO sys_role_permission(role_id,permission_id)
SELECT 1001,id FROM sys_permission
WHERE (code LIKE 'member:%' OR code LIKE 'organization:%') AND code <> 'member:sensitive:reveal';
INSERT IGNORE INTO sys_role_permission(role_id,permission_id)
SELECT 1002,id FROM sys_permission WHERE code LIKE 'member:%' OR code LIKE 'organization:%';
INSERT IGNORE INTO sys_role_permission(role_id,permission_id)
SELECT 1003,id FROM sys_permission WHERE code IN ('member:read','member:create','member:update','member:archive','organization:read','organization:assign');
INSERT IGNORE INTO sys_role_permission(role_id,permission_id)
SELECT 1004,id FROM sys_permission WHERE code IN ('member:read','member:update','organization:read','organization:assign');
INSERT IGNORE INTO sys_role_permission(role_id,permission_id)
SELECT 1005,id FROM sys_permission WHERE code IN ('member:read','organization:read');

INSERT IGNORE INTO data_scope_rule(id,role_id,resource_type,scope_type) VALUES
 (3101,1001,'MEMBER','ALL');

UPDATE member SET status=CASE WHEN member_type='TEACHER' THEN 'EMPLOYED' ELSE 'ENROLLED' END
WHERE status IN ('ACTIVE','PAUSED','LEFT','ARCHIVED');
