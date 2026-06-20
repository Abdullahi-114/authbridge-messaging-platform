USE message_db;

CREATE TABLE IF NOT EXISTS messages (
    id CHAR(36) PRIMARY KEY,
    producer_id CHAR(36) NOT NULL,
    content VARCHAR(280) NOT NULL,
    created_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS subscriptions (
    subscriber_id CHAR(36) NOT NULL,
    producer_id CHAR(36) NOT NULL,
    PRIMARY KEY (subscriber_id, producer_id)
);

INSERT IGNORE INTO messages (id, producer_id, content, created_at) VALUES
('11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'First message from producer', UNIX_TIMESTAMP()),
('33333333-3333-3333-3333-333333333333', '22222222-2222-2222-2222-222222222222', 'Second message from producer', UNIX_TIMESTAMP());

INSERT IGNORE INTO subscriptions (subscriber_id, producer_id) VALUES
('44444444-4444-4444-4444-444444444444', '22222222-2222-2222-2222-222222222222');

