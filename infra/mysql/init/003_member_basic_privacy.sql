SET NAMES utf8mb4;
SET time_zone = '+00:00';

CREATE TABLE IF NOT EXISTS member_basic_profile (
  member_id BIGINT NOT NULL PRIMARY KEY,
  father_name VARCHAR(100) NULL,
  father_contact_ciphertext TEXT NULL,
  mother_name VARCHAR(100) NULL,
  mother_contact_ciphertext TEXT NULL,
  cet4_score DECIMAL(5,2) NULL,
  cet6_score DECIMAL(5,2) NULL,
  undergraduate_school VARCHAR(150) NULL,
  life_plan VARCHAR(1000) NULL,
  created_by BIGINT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  version INT NOT NULL DEFAULT 0,
  CONSTRAINT fk_basic_profile_member FOREIGN KEY (member_id) REFERENCES member(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS direction_sensitive_authorization (
  direction_id BIGINT NOT NULL PRIMARY KEY,
  enabled TINYINT(1) NOT NULL DEFAULT 0,
  created_by BIGINT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_by BIGINT NULL,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  version INT NOT NULL DEFAULT 0,
  CONSTRAINT fk_sensitive_auth_direction FOREIGN KEY (direction_id) REFERENCES research_direction(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT IGNORE INTO member_basic_profile(
  member_id,father_name,father_contact_ciphertext,mother_name,mother_contact_ciphertext,
  cet4_score,cet6_score,undergraduate_school,life_plan,created_by,updated_by
)
SELECT member_id,father_name,father_phone_ciphertext,mother_name,mother_phone_ciphertext,
       cet4_score,cet6_score,undergraduate_school,plan_description,created_by,updated_by
FROM master_profile WHERE deleted=0;
