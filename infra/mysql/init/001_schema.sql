SET NAMES utf8mb4;
SET time_zone = '+00:00';

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT NOT NULL PRIMARY KEY,
  username VARCHAR(64) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  display_name VARCHAR(100) NOT NULL,
  member_id BIGINT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  failed_attempts INT NOT NULL DEFAULT 0,
  locked_until DATETIME(3) NULL,
  last_login_at DATETIME(3) NULL,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL, updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_user_username (username), UNIQUE KEY uk_user_member (member_id),
  KEY idx_user_status_deleted (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS sys_role (
  id BIGINT NOT NULL PRIMARY KEY, code VARCHAR(64) NOT NULL, name VARCHAR(100) NOT NULL,
  description VARCHAR(255) NULL, built_in TINYINT(1) NOT NULL DEFAULT 0,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL, updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_role_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS sys_permission (
  id BIGINT NOT NULL PRIMARY KEY, parent_id BIGINT NULL, code VARCHAR(128) NOT NULL,
  name VARCHAR(100) NOT NULL, type VARCHAR(20) NOT NULL, path VARCHAR(255) NULL,
  method VARCHAR(10) NULL, sort_order INT NOT NULL DEFAULT 0,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL, updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_permission_code (code), KEY idx_permission_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS sys_user_role (
  user_id BIGINT NOT NULL, role_id BIGINT NOT NULL,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (user_id, role_id), CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES sys_role(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS sys_role_permission (
  role_id BIGINT NOT NULL, permission_id BIGINT NOT NULL,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (role_id, permission_id), CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES sys_role(id),
  CONSTRAINT fk_rp_permission FOREIGN KEY (permission_id) REFERENCES sys_permission(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS data_scope_rule (
  id BIGINT NOT NULL PRIMARY KEY, role_id BIGINT NOT NULL, resource_type VARCHAR(64) NOT NULL,
  scope_type VARCHAR(20) NOT NULL, created_by BIGINT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), updated_by BIGINT NULL,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_scope_role_resource (role_id, resource_type, deleted),
  CONSTRAINT fk_scope_role FOREIGN KEY (role_id) REFERENCES sys_role(id),
  CONSTRAINT chk_scope_type CHECK (scope_type IN ('ALL','DIRECTION','GROUP','SELF','CUSTOM'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS data_grant (
  id BIGINT NOT NULL PRIMARY KEY, subject_type VARCHAR(20) NOT NULL, subject_id BIGINT NOT NULL,
  resource_type VARCHAR(64) NOT NULL, resource_id BIGINT NOT NULL, actions VARCHAR(255) NOT NULL,
  valid_from DATETIME(3) NULL, valid_to DATETIME(3) NULL,
  created_by BIGINT NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL, updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  deleted TINYINT(1) NOT NULL DEFAULT 0, version INT NOT NULL DEFAULT 0,
  KEY idx_grant_subject (subject_type, subject_id, resource_type, valid_to),
  KEY idx_grant_resource (resource_type, resource_id, valid_to)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS login_log (
  id BIGINT NOT NULL PRIMARY KEY, user_id BIGINT NULL, username VARCHAR(64) NOT NULL,
  ip_address VARCHAR(64) NOT NULL, user_agent VARCHAR(500) NULL, result VARCHAR(20) NOT NULL,
  failure_reason VARCHAR(100) NULL, created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  KEY idx_login_user_time (user_id, created_at), KEY idx_login_ip_time (ip_address, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS operation_log (
  id BIGINT NOT NULL PRIMARY KEY, operator_user_id BIGINT NULL, operation_type VARCHAR(64) NOT NULL,
  business_type VARCHAR(64) NOT NULL, business_id VARCHAR(64) NULL, request_method VARCHAR(10) NULL,
  request_path VARCHAR(255) NULL, ip_address VARCHAR(64) NOT NULL, result VARCHAR(20) NOT NULL,
  change_summary VARCHAR(1000) NULL, trace_id VARCHAR(64) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  KEY idx_operation_user_time (operator_user_id, created_at),
  KEY idx_operation_business (business_type, business_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT IGNORE INTO sys_role(id, code, name, description, built_in) VALUES
 (1001,'SUPER_ADMIN','超级管理员','系统配置和安全运维，不默认拥有敏感字段明文权限',1),
 (1002,'TEAM_LEADER','团队负责人','全团队业务管理',1),
 (1003,'DIRECTION_LEADER','方向负责人','本方向业务管理',1),
 (1004,'GROUP_LEADER','小组负责人','本小组业务管理',1),
 (1005,'MEMBER','普通成员','本人及明确授权数据',1),
 (1006,'AUDITOR','审计员','只读审计',1);

INSERT IGNORE INTO sys_permission(id,parent_id,code,name,type,path,method,sort_order) VALUES
 (2001,NULL,'dashboard:read','查看工作台','MENU','/dashboard','GET',10),
 (2002,NULL,'system:user:read','查看用户','API','/api/v1/users','GET',20),
 (2003,NULL,'system:user:create','创建用户','API','/api/v1/users','POST',21),
 (2004,NULL,'system:user:update','修改用户','API','/api/v1/users/*','PUT',22),
 (2005,NULL,'system:role:read','查看角色','API','/api/v1/roles','GET',30),
 (2006,NULL,'system:role:update','配置角色','API','/api/v1/roles/*','PUT',31),
 (2007,NULL,'system:permission:read','查看权限','API','/api/v1/permissions','GET',40),
 (2008,NULL,'system:data-scope:read','查看数据权限','API','/api/v1/data-scopes','GET',50),
 (2009,NULL,'system:data-scope:update','配置数据权限','API','/api/v1/data-scopes/*','PUT',51),
 (2010,NULL,'member:sensitive:reveal','查看敏感字段明文','BUTTON',NULL,NULL,90);

INSERT IGNORE INTO sys_role_permission(role_id, permission_id)
SELECT 1001,id FROM sys_permission WHERE code <> 'member:sensitive:reveal';
INSERT IGNORE INTO data_scope_rule(id,role_id,resource_type,scope_type) VALUES
 (3001,1001,'SYSTEM','ALL'),(3002,1002,'MEMBER','ALL'),(3003,1003,'MEMBER','DIRECTION'),
 (3004,1004,'MEMBER','GROUP'),(3005,1005,'MEMBER','SELF');

