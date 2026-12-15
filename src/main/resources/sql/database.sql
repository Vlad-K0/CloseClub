CREATE TABLE users
(
    id   SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);
CREATE TABLE user_access_keys
(
    qr_code    uuid PRIMARY KEY,
    id_user    INTEGER     NOT NULL REFERENCES users (id),
    is_active  BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
INSERT INTO users(name)
VALUES ('Иван'),
       ('Галина'),
       ('Владислав'),
       ('Владислав'),
       ('Станислав');
INSERT INTO user_access_keys(qr_code, id_user)
SELECT gen_random_uuid(), id
FROM users;
INSERT INTO user_access_keys(qr_code, id_user, is_active)
VALUES
(gen_random_uuid(), 6, FALSE);