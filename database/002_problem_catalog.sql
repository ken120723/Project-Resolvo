-- Run once against resolvo_db after the problem_category and problem_type
-- tables exist. Every statement is safe to run again: it only inserts missing
-- categories and types.

INSERT INTO problem_category (category_name)
SELECT 'Account & Access'
WHERE NOT EXISTS (
    SELECT 1 FROM problem_category
    WHERE category_name = 'Account & Access'
);

INSERT INTO problem_category (category_name)
SELECT 'Classroom & AV'
WHERE NOT EXISTS (
    SELECT 1 FROM problem_category
    WHERE category_name = 'Classroom & AV'
);

INSERT INTO problem_category (category_name)
SELECT 'Facilities & Power'
WHERE NOT EXISTS (
    SELECT 1 FROM problem_category
    WHERE category_name = 'Facilities & Power'
);

INSERT INTO problem_category (category_name)
SELECT 'Hardware'
WHERE NOT EXISTS (
    SELECT 1 FROM problem_category
    WHERE category_name = 'Hardware'
);

INSERT INTO problem_category (category_name)
SELECT 'Network & Internet'
WHERE NOT EXISTS (
    SELECT 1 FROM problem_category
    WHERE category_name = 'Network & Internet'
);

INSERT INTO problem_category (category_name)
SELECT 'Printing & Peripherals'
WHERE NOT EXISTS (
    SELECT 1 FROM problem_category
    WHERE category_name = 'Printing & Peripherals'
);

INSERT INTO problem_category (category_name)
SELECT 'Software'
WHERE NOT EXISTS (
    SELECT 1 FROM problem_category
    WHERE category_name = 'Software'
);

INSERT INTO problem_category (category_name)
SELECT 'Other'
WHERE NOT EXISTS (
    SELECT 1 FROM problem_category
    WHERE category_name = 'Other'
);

-- Account & Access
INSERT INTO problem_type (problem_category_id, problem_name, is_active)
SELECT c.problem_category_id, v.problem_name, 1
FROM problem_category c
CROSS JOIN (
    SELECT 'Password reset' AS problem_name
    UNION ALL SELECT 'Account locked'
    UNION ALL SELECT 'Email login issue'
    UNION ALL SELECT 'Multi-factor authentication issue'
    UNION ALL SELECT 'Permission or access request'
) v
WHERE c.category_name = 'Account & Access'
  AND NOT EXISTS (
      SELECT 1 FROM problem_type t
      WHERE t.problem_category_id = c.problem_category_id
        AND t.problem_name = v.problem_name
  );

-- Classroom & AV
INSERT INTO problem_type (problem_category_id, problem_name, is_active)
SELECT c.problem_category_id, v.problem_name, 1
FROM problem_category c
CROSS JOIN (
    SELECT 'Projector not working' AS problem_name
    UNION ALL SELECT 'No display output'
    UNION ALL SELECT 'Smart TV issue'
    UNION ALL SELECT 'Smart TV will not turn on'
    UNION ALL SELECT 'Smart TV cannot connect to laptop'
    UNION ALL SELECT 'Speaker or microphone issue'
    UNION ALL SELECT 'HDMI or display cable issue'
) v
WHERE c.category_name = 'Classroom & AV'
  AND NOT EXISTS (
      SELECT 1 FROM problem_type t
      WHERE t.problem_category_id = c.problem_category_id
        AND t.problem_name = v.problem_name
  );

-- Facilities & Power
INSERT INTO problem_type (problem_category_id, problem_name, is_active)
SELECT c.problem_category_id, v.problem_name, 1
FROM problem_category c
CROSS JOIN (
    SELECT 'Power outlet not working' AS problem_name
    UNION ALL SELECT 'Power interruption'
    UNION ALL SELECT 'UPS or extension issue'
    UNION ALL SELECT 'Computer laboratory equipment issue'
) v
WHERE c.category_name = 'Facilities & Power'
  AND NOT EXISTS (
      SELECT 1 FROM problem_type t
      WHERE t.problem_category_id = c.problem_category_id
        AND t.problem_name = v.problem_name
  );

-- Hardware
INSERT INTO problem_type (problem_category_id, problem_name, is_active)
SELECT c.problem_category_id, v.problem_name, 1
FROM problem_category c
CROSS JOIN (
    SELECT 'Desktop computer not working' AS problem_name
    UNION ALL SELECT 'Laptop not working'
    UNION ALL SELECT 'Monitor issue'
    UNION ALL SELECT 'Keyboard or mouse issue'
    UNION ALL SELECT 'Webcam issue'
) v
WHERE c.category_name = 'Hardware'
  AND NOT EXISTS (
      SELECT 1 FROM problem_type t
      WHERE t.problem_category_id = c.problem_category_id
        AND t.problem_name = v.problem_name
  );

-- Network & Internet
INSERT INTO problem_type (problem_category_id, problem_name, is_active)
SELECT c.problem_category_id, v.problem_name, 1
FROM problem_category c
CROSS JOIN (
    SELECT 'Cannot connect to Wi-Fi' AS problem_name
    UNION ALL SELECT 'Slow internet connection'
    UNION ALL SELECT 'No internet connection'
    UNION ALL SELECT 'LAN connection issue'
    UNION ALL SELECT 'Website or online service unavailable'
) v
WHERE c.category_name = 'Network & Internet'
  AND NOT EXISTS (
      SELECT 1 FROM problem_type t
      WHERE t.problem_category_id = c.problem_category_id
        AND t.problem_name = v.problem_name
  );

-- Printing & Peripherals
INSERT INTO problem_type (problem_category_id, problem_name, is_active)
SELECT c.problem_category_id, v.problem_name, 1
FROM problem_category c
CROSS JOIN (
    SELECT 'Printer not printing' AS problem_name
    UNION ALL SELECT 'Printer offline' 
    UNION ALL SELECT 'Scanner issue'
    UNION ALL SELECT 'Paper jam or low ink'
    UNION ALL SELECT 'USB device not detected'
) v
WHERE c.category_name = 'Printing & Peripherals'
  AND NOT EXISTS (
      SELECT 1 FROM problem_type t
      WHERE t.problem_category_id = c.problem_category_id
        AND t.problem_name = v.problem_name
  );

-- Software
INSERT INTO problem_type (problem_category_id, problem_name, is_active)
SELECT c.problem_category_id, v.problem_name, 1
FROM problem_category c
CROSS JOIN (
    SELECT 'Software installation request' AS problem_name
    UNION ALL SELECT 'Application will not open'
    UNION ALL SELECT 'Application error or crash'
    UNION ALL SELECT 'Operating system issue'
    UNION ALL SELECT 'Software license issue'
) v
WHERE c.category_name = 'Software'
  AND NOT EXISTS (
      SELECT 1 FROM problem_type t
      WHERE t.problem_category_id = c.problem_category_id
        AND t.problem_name = v.problem_name
  );

-- Other is available as the final type in every category, including Other.
INSERT INTO problem_type (problem_category_id, problem_name, is_active)
SELECT c.problem_category_id, 'Other', 1
FROM problem_category c
WHERE NOT EXISTS (
    SELECT 1 FROM problem_type t
    WHERE t.problem_category_id = c.problem_category_id
      AND t.problem_name = 'Other'
);
