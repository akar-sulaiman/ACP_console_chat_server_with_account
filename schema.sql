CREATE DATABASE IF NOT EXISTS chatdb;

USE chatdb;

CREATE TABLE users_info
(
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE rooms
(
    id INT PRIMARY KEY AUTO_INCREMENT,
    room_name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE messages
(
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    room_id INT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users_info(id),
    FOREIGN KEY (room_id) REFERENCES rooms(id)
);

INSERT INTO rooms (room_name)
VALUES
    ('general'),
    ('gaming'),
    ('music'),
    ('programming'),
    ('movies');

CREATE INDEX idx_room_history ON messages(room_id, id);
