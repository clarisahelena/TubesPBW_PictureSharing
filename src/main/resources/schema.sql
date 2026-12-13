-- command ini bakal ngapus gambar yang di upload kalau misal abis restart
-- DROP TABLE IF EXISTS picture_tags, pictures, tags, users CASCADE;

-- 1. users
CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL    PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,             
    password_hash VARCHAR(255) NOT NULL,             
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER' CHECK (role IN ('ADMIN', 'USER')),
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- 2. tags
CREATE TABLE IF NOT EXISTS tags (
    id   BIGSERIAL   PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- UNIQUE untuk membedakan huruf besar/kecil ("Sunset" != "sunset").
CREATE UNIQUE INDEX IF NOT EXISTS ux_tags_name_lower ON tags (LOWER(name));

-- 3. pictures
CREATE TABLE IF NOT EXISTS pictures (
    id          BIGSERIAL    PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    image_path  VARCHAR(255) NOT NULL UNIQUE,               
    description VARCHAR(120) NOT NULL,               
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

--kolom title
ALTER TABLE pictures ADD COLUMN IF NOT EXISTS title VARCHAR(100) NOT NULL DEFAULT '';

CREATE INDEX IF NOT EXISTS ix_pictures_user_id    ON pictures (user_id);        -- gambar milik user X
CREATE INDEX IF NOT EXISTS ix_pictures_created_at ON pictures (created_at DESC); -- gallery terbaru dulu

-- tabel favorite
CREATE TABLE IF NOT EXISTS favorites (
    user_id    INT NOT NULL REFERENCES users(id)    ON DELETE CASCADE,
    picture_id INT NOT NULL REFERENCES pictures(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, picture_id)
);

-- koleksi milik user
CREATE TABLE IF NOT EXISTS collections (
    id         BIGSERIAL   PRIMARY KEY,
    user_id    BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name       VARCHAR(50) NOT NULL,
    created_at TIMESTAMP   NOT NULL DEFAULT NOW()
);
-- nama koleksi unik per user, huruf besar/kecil dianggap sama
CREATE UNIQUE INDEX IF NOT EXISTS ux_collections_user_name ON collections (user_id, LOWER(name));

-- isi koleksi (penghubung koleksi dan gambar)
CREATE TABLE IF NOT EXISTS collection_pictures (
    collection_id BIGINT    NOT NULL REFERENCES collections (id) ON DELETE CASCADE,
    picture_id    BIGINT    NOT NULL REFERENCES pictures (id)    ON DELETE CASCADE,
    user_id       BIGINT    NOT NULL REFERENCES users (id)       ON DELETE CASCADE,
    added_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (collection_id, picture_id),
    UNIQUE (user_id, picture_id)
);

-- 4. picture_tags  (tabel penghubung)
CREATE TABLE IF NOT EXISTS picture_tags (
    picture_id BIGINT NOT NULL REFERENCES pictures (id) ON DELETE CASCADE,
    tag_id     BIGINT NOT NULL REFERENCES tags (id)     ON DELETE CASCADE,
    PRIMARY KEY (picture_id, tag_id)
);

ALTER TABLE users ADD COLUMN IF NOT EXISTS avatar_path VARCHAR(255);

CREATE INDEX IF NOT EXISTS ix_picture_tags_tag_id ON picture_tags (tag_id);