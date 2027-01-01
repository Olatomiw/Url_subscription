UPDATE users
SET first_name = 'Admin',
    last_name = 'User'
WHERE username = 'admin'
  AND (first_name IS NULL OR TRIM(first_name) = ''
    OR last_name IS NULL OR TRIM(last_name) = '');

UPDATE users
SET first_name = COALESCE(NULLIF(TRIM(first_name), ''), username),
    last_name = COALESCE(NULLIF(TRIM(last_name), ''), 'User')
WHERE first_name IS NULL OR TRIM(first_name) = ''
   OR last_name IS NULL OR TRIM(last_name) = '';

ALTER TABLE users
    MODIFY COLUMN first_name VARCHAR(100) NOT NULL,
    MODIFY COLUMN last_name VARCHAR(100) NOT NULL;
