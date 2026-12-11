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
    ('street')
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

--judul deskripsi untuk gambar
UPDATE pictures SET title = LEFT(description, 100) WHERE title = '';