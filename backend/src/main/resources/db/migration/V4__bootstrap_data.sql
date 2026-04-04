-- V4__bootstrap_data.sql
-- Minimum reference data required for the application to function in any environment.
-- Uses ON CONFLICT DO NOTHING so this is safe to re-run and does not conflict
-- with the dev seed data in V2 (which uses the same UUIDs).

INSERT INTO roles (id, code, name, active) VALUES
    ('22222222-0000-0000-0000-000000000001', 'USR', 'User',  TRUE),
    ('22222222-0000-0000-0000-000000000002', 'ADM', 'Admin', TRUE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO user_types (id, name, active) VALUES
    ('11111111-0000-0000-0000-000000000001', 'Standard', TRUE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO countries (id, name, active) VALUES
    ('33333333-0000-0000-0000-000000000001', 'United Kingdom', TRUE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO towns (id, name, active, country_id) VALUES
    ('44444444-0000-0000-0000-000000000001', 'London', TRUE, '33333333-0000-0000-0000-000000000001')
ON CONFLICT (id) DO NOTHING;
