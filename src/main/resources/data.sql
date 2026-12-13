-- 1. Users
INSERT INTO users (username, full_name, password_hash, role) VALUES
    ('admin',  'Administrator', '$2b$10$uQxRl/pFdGermq8/DUj.WuTu9PxN80fy3nkCzjvvxyCWC21SqqS.m', 'ADMIN'),
    ('anna',   'Audrianna',    '$2b$10$OngVJ5zxP0uRFbla11eClukcKTY.2/VHbNSy8QsBPBnpFbg0je6hG', 'USER'),
    ('sheryl', 'Sheryl Kimora',    '$2b$10$OngVJ5zxP0uRFbla11eClukcKTY.2/VHbNSy8QsBPBnpFbg0je6hG', 'USER'),
    ('ejan',   'Rayzan Wirayuda',  '$2b$10$OngVJ5zxP0uRFbla11eClukcKTY.2/VHbNSy8QsBPBnpFbg0je6hG', 'USER'),
    ('sasa',   'Clarisa Helena',   '$2b$10$OngVJ5zxP0uRFbla11eClukcKTY.2/VHbNSy8QsBPBnpFbg0je6hG', 'USER')
ON CONFLICT (username) DO NOTHING;

-- 2. Tags
INSERT INTO tags (name) VALUES
    ('sunset'),
    ('vacation'),
    ('beach'),
    ('mountain'),
    ('city'),
    ('food'),
    ('cat'),
    ('goldenhour'),
    ('weekend'),
    ('morning'),
    ('hiking'),
    ('night'),
    ('lights'),
    ('nature'),
    ('street'),
    ('meme'),
    ('book')
ON CONFLICT DO NOTHING;

-- 3. Pictures
INSERT INTO pictures (user_id, image_path, description)
SELECT u.id, v.image_path, v.description
FROM (VALUES
    ('anna',   'sample1.png', 'Sunset at the beach'),
    ('anna',   'sample2.png', 'Weekend getaway at the beach'),
    ('sheryl', 'sample3.png', 'Mountain view in the morning'),
    ('sheryl', 'sample4.png', 'City lights at night'),
    ('ejan',   'sample5.png', 'Dinner with friends'),
    ('sasa',   'sample6.png', 'Cat sleeping on the sofa'),
    ('ejan',   'sample7.jpg', 'Wildflower meadow below the mountains'),
    ('ejan',   'sample8.jpg', 'Busy city street between skyscrapers')
) AS v (username, image_path, description)
JOIN users u ON u.username = v.username
WHERE NOT EXISTS (
    SELECT 1 FROM pictures p WHERE p.image_path = v.image_path
);

-- 3b. gambar dummy (dummy_01.jpg sampai dummy_10.jpg)
INSERT INTO pictures (user_id, image_path, title, description)
SELECT u.id, v.image_path, v.title, v.description
FROM (VALUES
    ('sheryl', 'dummy_01.jpg', 'Deep Learning',                 'Studying underwater, the hardest exam there is'),
    ('anna',   'dummy_02.jpg', 'Busy Like an Official',         'When the boss says he is very busy'),
    ('ejan',   'dummy_03.jpg', 'Unicorn Ride',                  'A round white character riding a unicorn under a rainbow'),
    ('sasa',   'dummy_04.jpg', 'Late Night Mood',               'Sponge in a hoodie, sitting alone by the window'),
    ('sasa',   'dummy_05.jpg', 'Cat and Her Portrait',          'The cat checks a small drawing in a frame'),
    ('anna',   'dummy_06.jpg', 'How I Look at Pictures of You', 'A kitten staring at a black cat on the screen'),
    ('ejan',   'dummy_07.jpg', 'Time to Lock In',               'A bunny walks in front of an explosion'),
    ('sheryl', 'dummy_08.jpg', 'Full of Soup',                  'Snoopy, very full'),
    ('sheryl', 'dummy_09.jpg', 'Cat in the Bookshelf',          'A cat peeking out between the books'),
    ('anna',   'dummy_10.jpg', 'Reading Corner',                'Coffee, books, glasses, and a camera on the desk')
) AS v (username, image_path, title, description)
JOIN users u ON u.username = v.username
WHERE NOT EXISTS (
    SELECT 1 FROM pictures p WHERE p.image_path = v.image_path
);

-- 4. Relasi gambar dengan tag (satu gambar bisa banyak tag)
INSERT INTO picture_tags (picture_id, tag_id)
SELECT p.id, t.id
FROM (VALUES
    ('sample1.png', 'sunset'),
    ('sample1.png', 'beach'),
    ('sample1.png', 'vacation'),
    ('sample2.png', 'beach'),
    ('sample2.png', 'vacation'),
    ('sample2.png', 'sunset'),
    ('sample3.png', 'mountain'),
    ('sample3.png', 'vacation'),
    ('sample4.png', 'city'),
    ('sample5.png', 'food'),
    ('sample6.png', 'cat'),
    ('sample1.png', 'goldenhour'),
    ('sample2.png', 'weekend'),
    ('sample3.png', 'morning'),
    ('sample3.png', 'hiking'),
    ('sample4.png', 'night'),
    ('sample4.png', 'lights'),
    ('sample7.jpg', 'nature'),
    ('sample8.jpg', 'street'),
    ('sample8.jpg', 'city')
) AS v (image_path, tag_name)
JOIN pictures p ON p.image_path = v.image_path
JOIN tags t     ON t.name = v.tag_name
ON CONFLICT DO NOTHING;

-- 4b. tag untuk gambar dummy
INSERT INTO picture_tags (picture_id, tag_id)
SELECT p.id, t.id
FROM (VALUES
    -- 01 deep learning (orang baca di kolam)
    ('dummy_01.jpg', 'meme'),
    ('dummy_01.jpg', 'weekend'),

    -- 02 sibuk kaya pejabat (apel)
    ('dummy_02.jpg', 'meme'),
    ('dummy_02.jpg', 'food'),
    ('dummy_02.jpg', 'morning'),

    -- 03 unicorn bunny (pelangi, padang rumput)
    ('dummy_03.jpg', 'meme'),
    ('dummy_03.jpg', 'nature'),
    ('dummy_03.jpg', 'lights'),

    -- 04 spongebob hoodie (malam, jendela)
    ('dummy_04.jpg', 'meme'),
    ('dummy_04.jpg', 'night'),
    ('dummy_04.jpg', 'lights'),

    -- 05 kucing + gambar di bingkai
    ('dummy_05.jpg', 'cat'),
    ('dummy_05.jpg', 'morning'),
    ('dummy_05.jpg', 'weekend'),

    -- 06 kitten liat monitor
    ('dummy_06.jpg', 'cat'),
    ('dummy_06.jpg', 'meme'),
    ('dummy_06.jpg', 'night'),

    -- 07 time to lock in (ledakan oranye)
    ('dummy_07.jpg', 'meme'),
    ('dummy_07.jpg', 'goldenhour'),
    ('dummy_07.jpg', 'night'),

    -- 08 snoopy full of soup
    ('dummy_08.jpg', 'meme'),
    ('dummy_08.jpg', 'food'),

    -- 09 kucing di rak buku
    ('dummy_09.jpg', 'cat'),
    ('dummy_09.jpg', 'book'),
    ('dummy_09.jpg', 'night'),
    ('dummy_09.jpg', 'weekend'),

    -- 10 pojok baca (kopi, buku, kamera)
    ('dummy_10.jpg', 'book'),
    ('dummy_10.jpg', 'food'),
    ('dummy_10.jpg', 'morning'),
    ('dummy_10.jpg', 'weekend')
) AS v (image_path, tag_name)
JOIN pictures p ON p.image_path = v.image_path
JOIN tags t     ON t.name = v.tag_name
ON CONFLICT DO NOTHING;

--judul deskripsi untuk gambar
UPDATE pictures SET title = LEFT(description, 100) WHERE title = '';