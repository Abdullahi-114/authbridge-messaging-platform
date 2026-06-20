USE ums;

CREATE TABLE IF NOT EXISTS roles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS users (
    id CHAR(36) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    github_login VARCHAR(100) UNIQUE,
    created_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id CHAR(36) NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS auth_tokens (
    token_id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    role_name VARCHAR(50) NOT NULL,
    issued_at BIGINT NOT NULL,
    expires_at BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

INSERT IGNORE INTO roles(name) VALUES ('SUBSCRIBER'), ('PRODUCER'), ('ADMIN');

INSERT IGNORE INTO users(id, name, email, password, created_at)
VALUES
('44444444-4444-4444-4444-444444444444', 'Mohamed Subscriber', 'subscriber@test.com', 'password', UNIX_TIMESTAMP()),
('22222222-2222-2222-2222-222222222222', 'Ali Producer', 'producer@test.com', 'password', UNIX_TIMESTAMP());

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT '44444444-4444-4444-4444-444444444444', id
FROM roles
WHERE name = 'SUBSCRIBER';

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT '22222222-2222-2222-2222-222222222222', id
FROM roles
WHERE name = 'PRODUCER';

