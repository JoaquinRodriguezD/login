-- V2__insert_admin.sql

INSERT INTO roles (name) VALUES ('ROLE_ADMIN');
INSERT INTO roles (name) VALUES ('ROLE_USER');

-- Password is 'admin123' hashed with Argon2
INSERT INTO app_users (username, password_hash, enabled)
VALUES ('admin', '$argon2id$v=19$m=16384,t=2,p=1$WYwo5hC4I1gmNIJd/z3mLA$bDxUZAFIDb8vw/KStxDwCQYRtUDwQEE47KSnw0s61LU', true);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM app_users u, roles r WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';
