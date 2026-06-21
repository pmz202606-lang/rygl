SET NAMES utf8mb4;
SET time_zone = '+00:00';

ALTER TABLE member_basic_profile
  ADD COLUMN grade VARCHAR(30) NULL AFTER member_id,
  ADD COLUMN research_topic VARCHAR(500) NULL AFTER grade,
  ADD COLUMN undergraduate_major VARCHAR(150) NULL AFTER undergraduate_school,
  ADD COLUMN undergraduate_graduation_date DATE NULL AFTER undergraduate_major,
  ADD COLUMN undergraduate_rank INT NULL AFTER undergraduate_graduation_date,
  ADD COLUMN undergraduate_cohort_size INT NULL AFTER undergraduate_rank,
  ADD COLUMN master_school VARCHAR(150) NULL AFTER undergraduate_cohort_size,
  ADD COLUMN master_major VARCHAR(150) NULL AFTER master_school,
  ADD COLUMN master_graduation_date DATE NULL AFTER master_major,
  ADD COLUMN master_research_achievements VARCHAR(1000) NULL AFTER master_graduation_date,
  ADD COLUMN first_choice_school VARCHAR(150) NULL AFTER master_research_achievements,
  ADD COLUMN degree_type VARCHAR(50) NULL AFTER first_choice_school,
  ADD COLUMN exam_english DECIMAL(5,2) NULL AFTER degree_type,
  ADD COLUMN exam_math DECIMAL(5,2) NULL AFTER exam_english;

UPDATE member_basic_profile b
JOIN master_profile p ON p.member_id=b.member_id AND p.deleted=0
SET b.undergraduate_major=COALESCE(b.undergraduate_major,p.undergraduate_major),
    b.exam_english=COALESCE(b.exam_english,p.exam_english),
    b.exam_math=COALESCE(b.exam_math,p.exam_math)
WHERE b.undergraduate_major IS NULL OR b.exam_english IS NULL OR b.exam_math IS NULL;

UPDATE member_basic_profile b
JOIN doctor_profile p ON p.member_id=b.member_id AND p.deleted=0
SET b.undergraduate_major=COALESCE(b.undergraduate_major,p.undergraduate_major),
    b.master_school=COALESCE(b.master_school,p.master_school),
    b.master_major=COALESCE(b.master_major,p.master_major)
WHERE b.undergraduate_major IS NULL OR b.master_school IS NULL OR b.master_major IS NULL;
