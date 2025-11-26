-- Flyway migration: seed roles, permissions, and two users
-- Raw SQL without CTEs for maximum compatibility
-- Uses UUID functions or generates UUIDs inline
-- Passwords are pre-hashed with bcrypt

-- Enable UUID generation (PostgreSQL)
-- Comment out if using MySQL/MariaDB
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1) Insert Roles with conflict handling
INSERT INTO ROLES (id, name, description, active, is_default, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'ADMIN', 'Administrator role', true, false, 0, NOW(), NOW())
ON CONFLICT (name) DO UPDATE
    SET description = EXCLUDED.description,
        active = EXCLUDED.active,
        is_default = EXCLUDED.is_default,
        updated_at = NOW();

INSERT INTO ROLES (id, name, description, active, is_default, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'PRO_USER', 'Pro user role', true, false, 0, NOW(), NOW())
ON CONFLICT (name) DO UPDATE
    SET description = EXCLUDED.description,
        active = EXCLUDED.active,
        is_default = EXCLUDED.is_default,
        updated_at = NOW();

INSERT INTO ROLES (id, name, description, active, is_default, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'USER', 'Default user role', true, true, 0, NOW(), NOW())
ON CONFLICT (name) DO UPDATE
    SET description = EXCLUDED.description,
        active = EXCLUDED.active,
        is_default = EXCLUDED.is_default,
        updated_at = NOW();

-- 2) Insert Permissions
INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'user', 'read', 'Read users', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'user', 'write', 'Create/Update users', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'user', 'delete', 'Delete users', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'user', 'manage', 'Manage all user permissions', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'user', 'own', 'Operate on own user scope', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'role', 'read', 'Read roles', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'role', 'write', 'Create/Update roles', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'role', 'delete', 'Delete roles', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'role', 'manage', 'Manage roles and permissions', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'profile', 'read', 'Read profiles', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'profile', 'write', 'Create/Update profiles', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'profile', 'delete', 'Delete profiles', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

INSERT INTO PERMISSIONS (id, resource, action, description, active, version, created_at, updated_at)
VALUES (uuid_generate_v4(), 'profile', 'own', 'Operate on own profile', true, 0, NOW(), NOW())
ON CONFLICT (resource, action) DO UPDATE
    SET description = EXCLUDED.description, active = EXCLUDED.active, updated_at = NOW();

-- 3) Map permissions to roles
-- ADMIN gets all permissions
INSERT INTO ROLE_PERMISSIONS (id, role_id, permission_id, version, created_at, updated_at)
SELECT uuid_generate_v4(), r.id, p.id, 0, NOW(), NOW()
FROM ROLES r
         CROSS JOIN PERMISSIONS p
WHERE r.name = 'ADMIN'
  AND NOT EXISTS (
    SELECT 1 FROM ROLE_PERMISSIONS rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
);

-- PRO_USER gets: user:read, profile:read, profile:write, profile:own, role:read
INSERT INTO ROLE_PERMISSIONS (id, role_id, permission_id, version, created_at, updated_at)
SELECT uuid_generate_v4(), r.id, p.id, 0, NOW(), NOW()
FROM ROLES r
         CROSS JOIN PERMISSIONS p
WHERE r.name = 'PRO_USER'
  AND ((p.resource = 'user' AND p.action = 'read')
    OR (p.resource = 'profile' AND p.action IN ('read','write','own'))
    OR (p.resource = 'role' AND p.action = 'read'))
  AND NOT EXISTS (
    SELECT 1 FROM ROLE_PERMISSIONS rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
);

-- USER gets: user:read, profile:read, profile:own
INSERT INTO ROLE_PERMISSIONS (id, role_id, permission_id, version, created_at, updated_at)
SELECT uuid_generate_v4(), r.id, p.id, 0, NOW(), NOW()
FROM ROLES r
         CROSS JOIN PERMISSIONS p
WHERE r.name = 'USER'
  AND ((p.resource = 'user' AND p.action = 'read')
    OR (p.resource = 'profile' AND p.action IN ('read','own')))
  AND NOT EXISTS (
    SELECT 1 FROM ROLE_PERMISSIONS rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
);

-- 4) Insert Users
-- Password 'password' pre-hashed with bcrypt (cost 12)
-- Hash: $2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYqR4p5NcDq

INSERT INTO USERS (
    id, username, password, email,
    account_non_expired, account_non_locked, credentials_non_expired,
    version, created_at, updated_at
)
VALUES (
           uuid_generate_v4(),
           'admin',
           '$2a$12$sbO9PJoAxUf2PdkKvHcUTe05UM13tZf.jWtWm.9r95sG6vcV.7hEK',
           'gaurav.kumar.deve@gmail.com',
           true, true, true,
           0, NOW(), NOW()
       )
ON CONFLICT (username) DO UPDATE
    SET email = EXCLUDED.email,
        updated_at = NOW();

INSERT INTO USERS (
    id, username, password, email,
    account_non_expired, account_non_locked, credentials_non_expired,
    version, created_at, updated_at
)
VALUES (
           uuid_generate_v4(),
           'jane',
           '$2a$12$sbO9PJoAxUf2PdkKvHcUTe05UM13tZf.jWtWm.9r95sG6vcV.7hEK',
           'jane@example.com',
           true, true, true,
           0, NOW(), NOW()
       )
ON CONFLICT (username) DO UPDATE
    SET email = EXCLUDED.email,
        updated_at = NOW();

-- 5) Insert User Metadata
INSERT INTO USER_METADATA (id, user_id, email_verified, failed_login_attempts, version, created_at, updated_at)
SELECT uuid_generate_v4(), u.id, false, 0, 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'admin'
  AND NOT EXISTS (SELECT 1 FROM USER_METADATA m WHERE m.user_id = u.id);

INSERT INTO USER_METADATA (id, user_id, email_verified, failed_login_attempts, version, created_at, updated_at)
SELECT uuid_generate_v4(), u.id, false, 0, 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'jane'
  AND NOT EXISTS (SELECT 1 FROM USER_METADATA m WHERE m.user_id = u.id);

-- 6) Insert User Profiles
INSERT INTO USER_PROFILE (id, user_id, first_name, middle_name, last_name, version, created_at, updated_at)
SELECT uuid_generate_v4(), u.id, 'System', '', 'Admin', 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'admin'
  AND NOT EXISTS (SELECT 1 FROM USER_PROFILE p WHERE p.user_id = u.id);

INSERT INTO USER_PROFILE (id, user_id, first_name, middle_name, last_name, version, created_at, updated_at)
SELECT uuid_generate_v4(), u.id, 'Jane', '', 'Doe', 0, NOW(), NOW()
FROM USERS u
WHERE u.username = 'jane'
  AND NOT EXISTS (SELECT 1 FROM USER_PROFILE p WHERE p.user_id = u.id);

-- 7) Assign Roles to Users
-- admin -> ADMIN role
INSERT INTO USER_ROLES (id, user_id, role_id, version, created_at, updated_at)
SELECT uuid_generate_v4(), u.id, r.id, 0, NOW(), NOW()
FROM USERS u
         CROSS JOIN ROLES r
WHERE u.username = 'admin'
  AND r.name = 'ADMIN'
  AND NOT EXISTS (
    SELECT 1 FROM USER_ROLES ur
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);

-- jane -> PRO_USER role
INSERT INTO USER_ROLES (id, user_id, role_id, version, created_at, updated_at)
SELECT uuid_generate_v4(), u.id, r.id, 0, NOW(), NOW()
FROM USERS u
         CROSS JOIN ROLES r
WHERE u.username = 'jane'
  AND r.name = 'PRO_USER'
  AND NOT EXISTS (
    SELECT 1 FROM USER_ROLES ur
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);