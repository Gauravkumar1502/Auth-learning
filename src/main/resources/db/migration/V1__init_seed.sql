-- Flyway migration: seed roles, permissions, and two users
-- Idempotent inserts using ON CONFLICT/NOT EXISTS
-- Requires pgcrypto for gen_random_uuid() and crypt()

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1) Roles: ADMIN, PRO_USER, USER
WITH upsert_admin AS (
    INSERT INTO ROLES (id, name, description, active, is_default, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'ADMIN', 'Administrator role', true, false, 0, NOW(), NOW())
    ON CONFLICT (name) DO UPDATE
        SET description = EXCLUDED.description,
            active = EXCLUDED.active,
            is_default = EXCLUDED.is_default,
            updated_at = NOW()
    RETURNING id
), upsert_pro AS (
    INSERT INTO ROLES (id, name, description, active, is_default, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'PRO_USER', 'Pro user role', true, false, 0, NOW(), NOW())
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

-- 2) Permissions: for resources user, role, profile; actions read, write, delete, manage, own
WITH
p1 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'user', 'read', 'Read users', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p2 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'user', 'write', 'Create/Update users', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p3 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'user', 'delete', 'Delete users', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p4 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'user', 'manage', 'Manage all user permissions', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p5 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'user', 'own', 'Operate on own user scope', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p6 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'role', 'read', 'Read roles', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p7 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'role', 'write', 'Create/Update roles', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p8 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'role', 'delete', 'Delete roles', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p9 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'role', 'manage', 'Manage roles and permissions', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p10 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'profile', 'read', 'Read profiles', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p11 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'profile', 'write', 'Create/Update profiles', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p12 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'profile', 'delete', 'Delete profiles', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
), p13 AS (
    INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
    VALUES (gen_random_uuid(), 'profile', 'own', 'Operate on own profile', true, 0, NOW(), NOW())
    ON CONFLICT (resource, action) DO UPDATE SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW()
    RETURNING id
)
SELECT 1;

-- 3) Map permissions to roles
-- ADMIN gets all permissions
INSERT INTO ROLE_PERMISSIONS (id, role_id, permission_id, version, created_at, updated_at)
SELECT gen_random_uuid(), r_admin.id, p.id, 0, NOW(), NOW()
FROM ROLES r_admin
JOIN PERMISSIONS p ON true
WHERE r_admin.name = 'ADMIN'
  AND NOT EXISTS (
      SELECT 1 FROM ROLE_PERMISSIONS rp WHERE rp.role_id = r_admin.id AND rp.permission_id = p.id
  );

-- PRO_USER gets: user:read, profile:read, profile:write, profile:own, role:read
INSERT INTO ROLE_PERMISSIONS (id, role_id, permission_id, version, created_at, updated_at)
SELECT gen_random_uuid(), r_pro.id, p.id, 0, NOW(), NOW()
FROM ROLES r_pro
JOIN PERMISSIONS p ON (p.resource = 'user' AND p.action = 'read')
                  OR (p.resource = 'profile' AND p.action IN ('read','write','own'))
                  OR (p.resource = 'role' AND p.action = 'read')
WHERE r_pro.name = 'PRO_USER'
  AND NOT EXISTS (
      SELECT 1 FROM ROLE_PERMISSIONS rp WHERE rp.role_id = r_pro.id AND rp.permission_id = p.id
  );

-- USER gets: user:read, profile:read, profile:own
INSERT INTO ROLE_PERMISSIONS (id, role_id, permission_id, version, created_at, updated_at)
SELECT gen_random_uuid(), r_user.id, p.id, 0, NOW(), NOW()
FROM ROLES r_user
JOIN PERMISSIONS p ON (p.resource = 'user' AND p.action = 'read')
                  OR (p.resource = 'profile' AND p.action IN ('read','own'))
WHERE r_user.name = 'USER'
  AND NOT EXISTS (
      SELECT 1 FROM ROLE_PERMISSIONS rp WHERE rp.role_id = r_user.id AND rp.permission_id = p.id
  );

-- 4) Users: admin and pro (jane promoted to PRO_USER for demo)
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
), pro_user AS (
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

-- 5) Ensure metadata and profiles
-- admin
INSERT INTO USER_METADATA (id, user_id, email_verified, failed_login_attempts, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, false, 0, 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'admin'
  AND NOT EXISTS (SELECT 1 FROM USER_METADATA m WHERE m.user_id = u.id);

INSERT INTO USER_PROFILE (id, user_id, first_name, middle_name, last_name, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, 'System', '', 'Admin', 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'admin'
  AND NOT EXISTS (SELECT 1 FROM USER_PROFILE p WHERE p.user_id = u.id);

-- jane
INSERT INTO USER_METADATA (id, user_id, email_verified, failed_login_attempts, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, false, 0, 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'jane'
  AND NOT EXISTS (SELECT 1 FROM USER_METADATA m WHERE m.user_id = u.id);

INSERT INTO USER_PROFILE (id, user_id, first_name, middle_name, last_name, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, 'Jane', '', 'Doe', 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'jane'
  AND NOT EXISTS (SELECT 1 FROM USER_PROFILE p WHERE p.user_id = u.id);

-- 6) Role assignments
-- admin -> ADMIN
INSERT INTO USER_ROLES (id, user_id, role_id, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, r.id, 0, NOW(), NOW()
FROM USERS u
JOIN ROLES r ON r.name = 'ADMIN'
WHERE u.username = 'admin'
  AND NOT EXISTS (SELECT 1 FROM USER_ROLES ur WHERE ur.user_id = u.id AND ur.role_id = r.id);

-- jane -> PRO_USER
INSERT INTO USER_ROLES (id, user_id, role_id, version, created_at, updated_at)
SELECT gen_random_uuid(), u.id, r.id, 0, NOW(), NOW()
FROM USERS u
JOIN ROLES r ON r.name = 'PRO_USER'
WHERE u.username = 'jane'
  AND NOT EXISTS (SELECT 1 FROM USER_ROLES ur WHERE ur.user_id = u.id AND ur.role_id = r.id);
