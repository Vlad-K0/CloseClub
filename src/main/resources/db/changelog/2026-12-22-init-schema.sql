--liquibase formatted sql

--changeset vladislav:1
CREATE TABLE users
(
    id   SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);
--rollback DROP TABLE users;

--changeset vladislav:2
CREATE TABLE user_access_keys
(
    qr_code    uuid PRIMARY KEY,
    id_user    INTEGER     NOT NULL REFERENCES users (id),
    is_active  BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
--rollback DROP TABLE user_access_keys;

--changeset vladislav:3
INSERT INTO users(name)
VALUES ('Иван'),
       ('Галина'),
       ('Владислав'),
       ('Владислав'),
       ('Станислав');
--rollback DELETE FROM users;

--changeset vladislav:4
INSERT INTO user_access_keys(qr_code, id_user)
SELECT gen_random_uuid(), id
FROM users;
--rollback DELETE FROM user_access_keys;
