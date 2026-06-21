SET NAMES utf8mb4;
SET time_zone = '+00:00';

ALTER TABLE research_direction
  ADD COLUMN sort_order INT NOT NULL DEFAULT 0 AFTER status;

SET @direction_sort := 0;
UPDATE research_direction
SET sort_order=(@direction_sort := @direction_sort + 10)
WHERE deleted=0
ORDER BY name,id;
