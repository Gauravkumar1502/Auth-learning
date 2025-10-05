-- Initialize roles, permissions, users, and mappings
-- Requirements:
-- - No hardcoded UUIDs: use Postgres gen_random_uuid()
-- - Hash passwords without hardcoding: use pgcrypto crypt() with bcrypt (bf)
-- - Be idempotent: use ON CONFLICT or WHERE NOT EXISTS patterns

-- Ensure required extension is available (provides gen_random_uuid and crypt)
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1) Roles
WITH upsert_admin AS (
    INSERT INTO ROLES (id, name, description, active, is_default, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'ADMIN', 'Administrator role', true, false, 0, NOW(), NOW())
    ON CONFLICT (name) DO UPDATE
        SET description = EXCLUDED.description,
            active = EXCLUDED.active,
            is_default = EXCLUDED.is_default,
            updated_at = NOW()
    RETURNING id
), upsert_user AS (
    INSERT INTO ROLES (id, name, description, active, is_default, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'USER', 'Default user role', true, true, 0, NOW(), NOW())
    ON CONFLICT (name) DO UPDATE
        SET description = EXCLUDED.description,
            active = EXCLUDED.active,
            is_default = EXCLUDED.is_default,
            updated_at = NOW()
    RETURNING id
)
SELECT 1;

-- Get role IDs
WITH r AS (
    SELECT name, id FROM ROLES WHERE name IN ('ADMIN', 'USER')
)
SELECT 1;

-- 2) Permissions (4–5 permissions)
WITH p1 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'user', 'read', 'Read users', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE
        SET description = EXCLUDED.description,
            active = EXCLUDED.active,
            updated_at = NOW()
    RETURNING id
), p2 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'user', 'write', 'Create/Update users', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE
        SET description = EXCLUDED.description,
            active = EXCLUDED.active,
            updated_at = NOW()
    RETURNING id
), p3 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'role', 'read', 'Read roles', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE
        SET description = EXCLUDED.description,
            active = EXCLUDED.active,
            updated_at = NOW()
    RETURNING id
), p4 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'role', 'write', 'Create/Update roles', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE
        SET description = EXCLUDED.description,
            active = EXCLUDED.active,
            updated_at = NOW()
    RETURNING id
), p5 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'profile', 'read', 'Read own profile', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE
        SET description = EXCLUDED.description,
            active = EXCLUDED.active,
            updated_at = NOW()
    RETURNING id
)
SELECT 1;

-- 3) Map permissions to roles
-- ADMIN -> all permissions
INSERT INTO ROLE_PERMISSIONS (id, role_id, permission_id, version, created_at, updated_at)
SELECT gen_random_uuid(), r_admin.id, p.id, 0, NOW(), NOW()
FROM ROLES r_admin
JOIN PERMISSIONS p ON true
WHERE r_admin.name = 'ADMIN'
  AND NOT EXISTS (
      SELECT 1 FROM ROLE_PERMISSIONS rp
      WHERE rp.role_id = r_admin.id AND rp.permission_id = p.id
  );

-- USER -> limited permissions (user:read, profile:read)
INSERT INTO ROLE_PERMISSIONS (id, role_id, permission_id, version, created_at, updated_at)
SELECT gen_random_uuid(), r_user.id, p.id, 0, NOW(), NOW()
FROM ROLES r_user
JOIN PERMISSIONS p ON (p.resource = 'user' AND p.action = 'read') OR (p.resource = 'profile' AND p.action = 'read')
WHERE r_user.name = 'USER'
  AND NOT EXISTS (
      SELECT 1 FROM ROLE_PERMISSIONS rp
      WHERE rp.role_id = r_user.id AND rp.permission_id = p.id
  );

-- 4) Users (two users)
-- Passwords will be BCrypt via pgcrypto: crypt('password', gen_salt('bf', 12))
WITH admin_user AS (
    INSERT INTO USERS (
        id, username, password, email,
        account_non_expired, account_non_locked, credentials_non_expired,
        version, created_at, updated_at
    )
    VALUES (
        gen_random_uuid(), 'admin', crypt('password', gen_salt('bf', 12)), 'admin@example.com',
        true, true, true,
        0, NOW(), NOW()
    )
    ON CONFLICT (username) DO UPDATE
        SET email = EXCLUDED.email,
            updated_at = NOW()
    RETURNING id
), normal_user AS (
    INSERT INTO USERS (
        id, username, password, email,
        account_non_expired, account_non_locked, credentials_non_expired,
        version, created_at, updated_at
    )
    VALUES (
        gen_random_uuid(), 'jane', crypt('password', gen_salt('bf', 12)), 'jane@example.com',
        true, true, true,
        0, NOW(), NOW()
    )
    ON CONFLICT (username) DO UPDATE
        SET email = EXCLUDED.email,
            updated_at = NOW()
    RETURNING id
)
SELECT 1;

-- 5) Ensure USER_METADATA and USER_PROFILE for each user (idempotent)
-- USER_METADATA for admin
INSERT INTO USER_METADATA (id, user_id, email_verified, failed_login_attempts, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, false, 0, 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM USER_METADATA m WHERE m.user_id = u.id
  );

-- USER_PROFILE for admin
INSERT INTO USER_PROFILE (id, user_id, first_name, middle_name, last_name, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, 'System', '', 'Admin', 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM USER_PROFILE p WHERE p.user_id = u.id
  );

-- USER_METADATA for jane
INSERT INTO USER_METADATA (id, user_id, email_verified, failed_login_attempts, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, false, 0, 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'jane'
  AND NOT EXISTS (
      SELECT 1 FROM USER_METADATA m WHERE m.user_id = u.id
  );

-- USER_PROFILE for jane
INSERT INTO USER_PROFILE (id, user_id, first_name, middle_name, last_name, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, 'Jane', '', 'Doe', 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'jane'
  AND NOT EXISTS (
      SELECT 1 FROM USER_PROFILE p WHERE p.user_id = u.id
  );

-- 6) Assign roles to users
-- admin -> ADMIN
INSERT INTO USER_ROLES (id, user_id, role_id, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, r.id, 0, NOW(), NOW()
FROM USERS u
JOIN ROLES r ON r.name = 'ADMIN'
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM USER_ROLES ur WHERE ur.user_id = u.id AND ur.role_id = r.id
  );

-- jane -> USER
INSERT INTO USER_ROLES (id, user_id, role_id, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, r.id, 0, NOW(), NOW()
FROM USERS u
JOIN ROLES r ON r.name = 'USER'
WHERE u.username = 'jane'
  AND NOT EXISTS (
      SELECT 1 FROM USER_ROLES ur WHERE ur.user_id = u.id AND ur.role_id = r.id
  );
