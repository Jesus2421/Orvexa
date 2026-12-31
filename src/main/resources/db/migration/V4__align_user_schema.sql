ALTER TABLE app_users RENAME TO users;

ALTER TABLE users
    ADD COLUMN first_name VARCHAR(100),
    ADD COLUMN last_name VARCHAR(150);

UPDATE users
SET first_name = split_part(btrim(full_name), ' ', 1),
    last_name = btrim(
        substring(
            btrim(full_name)
            FROM position(' ' IN btrim(full_name) || ' ') + 1
        )
    );

ALTER TABLE users
    ALTER COLUMN first_name SET NOT NULL,
    ALTER COLUMN last_name SET NOT NULL;

ALTER TABLE users RENAME COLUMN active TO enabled;

ALTER TABLE users
    ADD COLUMN updated_at TIMESTAMP WITHOUT TIME ZONE
        NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC');

ALTER TABLE users
    ALTER COLUMN created_at TYPE TIMESTAMP WITHOUT TIME ZONE
        USING created_at AT TIME ZONE 'UTC';

ALTER TABLE users
    RENAME CONSTRAINT app_users_email_key TO uk_users_email;

ALTER TABLE organization_memberships
    ALTER COLUMN created_at TYPE TIMESTAMP WITHOUT TIME ZONE
        USING created_at AT TIME ZONE 'UTC';
