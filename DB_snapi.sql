
DROP TABLE IF EXISTS comments, post_likes, post_tags, posts, tags, users CASCADE;

CREATE TABLE users (
    id_user  VARCHAR(36)  PRIMARY KEY,
    email    VARCHAR(100) NOT NULL UNIQUE,
    username VARCHAR(100) NOT NULL UNIQUE,
    fullname VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(10)  NOT NULL CHECK (role IN ('user', 'admin'))
);

CREATE TABLE tags (
    id_tag   VARCHAR(36) PRIMARY KEY,
    tag_name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE posts (
    id_post      VARCHAR(36)  PRIMARY KEY,
    id_user      VARCHAR(36)  NOT NULL REFERENCES users(id_user) ON DELETE CASCADE,
    image_url    VARCHAR(255) NOT NULL,
    description  VARCHAR(120),
    created_date DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE post_tags (
    id_post VARCHAR(36) NOT NULL REFERENCES posts(id_post) ON DELETE CASCADE,
    id_tag  VARCHAR(36) NOT NULL REFERENCES tags(id_tag)   ON DELETE CASCADE,
    PRIMARY KEY (id_post, id_tag)
);

CREATE TABLE post_likes (
    id_post VARCHAR(36) NOT NULL REFERENCES posts(id_post) ON DELETE CASCADE,
    id_user VARCHAR(36) NOT NULL REFERENCES users(id_user) ON DELETE CASCADE,
    PRIMARY KEY (id_post, id_user)
);

CREATE TABLE comments (
    id_comment   VARCHAR(36) PRIMARY KEY,
    id_post      VARCHAR(36) NOT NULL REFERENCES posts(id_post) ON DELETE CASCADE,
    id_user      VARCHAR(36) NOT NULL REFERENCES users(id_user) ON DELETE CASCADE,
    content      VARCHAR(255) NOT NULL,
    created_date DATE NOT NULL DEFAULT CURRENT_DATE
);

-- Data awal. 
INSERT INTO users (id_user, email, username, fullname, password, role) VALUES
('u-admin', 'admin.snapi@gmail.com',  'admin_snapi', 'Admin Snapi',    'i1+88iLh6kMuY9UXWnmEDg==:NdZWVTM+CS4XVM/fQTc7c7FhDCFjAc+aENJ03SKTMrw=', 'admin'),
('u-budi',  'budi.santoso@gmail.com', 'budisantoso', 'Budi Santoso',   'nv4HiigrWbNK7jxO9GEnuw==:41dOeZUBMYGQFCYtObekTOdT+QXTFAdiUeDy4LYRBJ0=', 'user');

INSERT INTO tags (id_tag, tag_name) VALUES
('t-alam','alam'),('t-kuliner','kuliner'),('t-travel','travel'),('t-kopi','kopi'),
('t-senja','senja'),('t-kota','kota'),('t-kucing','kucing'),('t-pantai','pantai'),
('t-gunung','gunung'),('t-hobi','hobi');

INSERT INTO posts (id_post, id_user, image_url, description) VALUES
('p-01','u-budi','img/foto_01.jpg','Menikmati suasana sore di pinggir pantai sambil menunggu matahari terbenam.'),
('p-02','u-budi','img/foto_02.jpg','Secangkir kopi hangat untuk memulai hari.'),
('p-03','u-budi','img/foto_03.jpg','Pemandangan dari puncak gunung.');

INSERT INTO post_tags (id_post, id_tag) VALUES
('p-01','t-alam'),('p-01','t-senja'),('p-01','t-pantai'),
('p-02','t-kuliner'),('p-02','t-kopi'),
('p-03','t-alam'),('p-03','t-travel'),('p-03','t-gunung');
