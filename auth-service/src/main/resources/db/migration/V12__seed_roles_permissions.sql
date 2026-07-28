-- ============================================================================
-- Baseline RBAC seed data
-- ============================================================================

INSERT INTO permissions (id, name, permission_type) VALUES
                                                        (gen_random_uuid(), 'EMPLOYEE_READ',        'STANDARD'),
                                                        (gen_random_uuid(), 'EMPLOYEE_WRITE',       'STANDARD'),
                                                        (gen_random_uuid(), 'EMPLOYEE_DELETE',      'STANDARD'),
                                                        (gen_random_uuid(), 'USER_READ',            'ADMIN'),
                                                        (gen_random_uuid(), 'USER_WRITE',           'ADMIN'),
                                                        (gen_random_uuid(), 'USER_DEACTIVATE',      'ADMIN'),
                                                        (gen_random_uuid(), 'ROLE_MANAGE',          'ADMIN'),
                                                        (gen_random_uuid(), 'SERVICE_INTROSPECT',   'SERVICE')
    ON CONFLICT (name) DO NOTHING;

INSERT INTO roles (id, name, role_type) VALUES
                                            (gen_random_uuid(), 'NURSE',            'STANDARD'),
                                            (gen_random_uuid(), 'DOCTOR',           'STANDARD'),
                                            (gen_random_uuid(), 'HR_ADMIN',         'STANDARD'),
                                            (gen_random_uuid(), 'SYSTEM_ADMIN',     'ADMIN'),
                                            (gen_random_uuid(), 'SERVICE_ACCOUNT',  'SERVICE')
    ON CONFLICT (name) DO NOTHING;

-- NURSE / DOCTOR: read-only employee directory access
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name IN ('NURSE', 'DOCTOR') AND p.name = 'EMPLOYEE_READ'
    ON CONFLICT DO NOTHING;

-- HR_ADMIN: full employee lifecycle management
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'HR_ADMIN' AND p.name IN ('EMPLOYEE_READ', 'EMPLOYEE_WRITE', 'EMPLOYEE_DELETE')
    ON CONFLICT DO NOTHING;

-- SYSTEM_ADMIN: full identity administration
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'SYSTEM_ADMIN'
  AND p.name IN ('USER_READ', 'USER_WRITE', 'USER_DEACTIVATE', 'ROLE_MANAGE')
    ON CONFLICT DO NOTHING;

-- SERVICE_ACCOUNT: used exclusively by crud-service's Feign client to introspect user profiles
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'SERVICE_ACCOUNT' AND p.name = 'SERVICE_INTROSPECT'
    ON CONFLICT DO NOTHING;