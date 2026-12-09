-- The purge (R41.4, D94, D122): an audit row keeps the counselor view but loses the student (null = the
-- deleted-student placeholder), and a purge's activity row has no admin (null = the system, D117).
ALTER TABLE audit_log ALTER COLUMN student_id DROP NOT NULL;
ALTER TABLE admin_activity ALTER COLUMN admin_id DROP NOT NULL;
