INSERT INTO roles (name)
VALUES ('ADMIN')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO roles (name)
VALUES ('USER')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO users (full_name, email, password_hash)
VALUES (
    'System Administrator',
    'admin@ticketing.local',
    '$2a$10$9zA9Y0J7o5Dqj8H0YkYq0uA4wU4WwzA0lK4Yj1m8v0Yt7mM3jPp9C'
)
ON DUPLICATE KEY UPDATE
    full_name = VALUES(full_name),
    password_hash = VALUES(password_hash);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON r.name = 'ADMIN'
WHERE u.email = 'admin@ticketing.local'
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id),
    role_id = VALUES(role_id);