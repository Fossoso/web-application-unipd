-- 0. User Roles
INSERT INTO userrole (id, description, created, last_update, isActive) VALUES
                                                                           (0, 'Standard User', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true),
                                                                           (1, 'Staff', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true),
                                                                           (2, 'Admin', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

-- 1. Age Ratings
INSERT INTO AgeRating (name, description) VALUES
                                              ('T', 'Suitable for all'),
                                              ('6+', 'Suitable for children aged 6 and over'),
                                              ('12+', 'Suitable for children aged 12 and over'),
                                              ('15+', 'Suitable for people aged 15 and over'),
                                              ('18+', 'Adults only');

-- 2. Genres
INSERT INTO Genre (name) VALUES
                             ('Action'), ('Adventure'), ('Animation'), ('Comedy'), ('Crime'),
                             ('Documentary'), ('Drama'), ('Family'), ('Fantasy'), ('Horror'),
                             ('Musical'), ('Sci-Fi'), ('Thriller'), ('Western');

-- 3. Movie Roles
INSERT INTO MovieRole (name) VALUES
                                 ('Actor'), ('Director');

-- 4. Movies
INSERT INTO Movie (title, synopsis, release_year, running_time, rating, base_price_eur, poster_pic, trailer) VALUES
                                                                                                                 ('Wicked: For Good', 'The untold story of the witches of Oz, focusing on Elphaba and Glinda.', 2025, 160, 2, 19.99, 'wicked.jpg', '6COmYeLsz4c'),
                                                                                                                 ('Oppenheimer', 'The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb.', 2023, 180, 3, 3.99, 'oppenheimer.jpg', 'uYPbbksJxIg'),
                                                                                                                 ('Superman', 'The journey of Superman to reconcile his Kryptonian heritage with his human upbringing.', 2025, 145, 3, 15.99, 'superman.jpg', 'uhUht6vAsMY'),
                                                                                                                 ('Dune: Part Two', 'Paul Atreides unites with Chani and the Fremen while on a warpath of revenge.', 2024, 166, 3, 4.99, 'dune2.jpg', 'Way9Dexny3w'),
                                                                                                                 ('Project Hail Mary', 'An astronaut wakes up on a spaceship with no memory and must save humanity.', 2026, 130, 3, 19.99, 'hail_mary.jpg', 'm08TxIsFTRI'),
                                                                                                                 ('The Super Mario Bros. Movie', 'A plumber named Mario travels through an underground labyrinth with his brother.', 2023, 92, 1, 2.99, 'mario.jpg', 'TnGl01FkMMo'),
                                                                                                                 ('Barbie', 'Barbie and Ken are having the time of their lives in the colorful and seemingly perfect world.', 2023, 114, 2, 3.99, 'barbie.jpg', 'pBk4NYhWNMM'),
                                                                                                                 ('Dracula', 'A modern reimagining of the classic vampire tale.', 2025, 120, 5, 12.99, 'dracula.jpg', 'w05UztF-3xY'),
                                                                                                                 ('Sing 2', 'Buster Moon and his all-star cast of performers prepare to launch their most dazzling stage extravaganza.', 2021, 110, 1, 2.99, 'sing2.jpg', 'EPZu5MA2uqI'),
                                                                                                                 ('A Minecraft Movie', 'Four misfits are suddenly pulled through a mysterious portal into a bizarre cubic wonderland.', 2025, 101, 1, 4.99, 'poster_minecraft.jpg', 'wJO_vIDZn-I');

-- 5. Categories
INSERT INTO Category (name, description) VALUES
                                             ('Home Premiere', 'Straight from the Cinema to your home.'),
                                             ('Most Popular', 'The trending titles everyone is watching right now.'),
                                             ('Movie Deals', 'Great films at a special discounted price.'),
                                             ('Kids & Family', 'Entertainment for the little ones and the whole family.'),
                                             ('Must-See', 'Critics choice and award-winning masterpieces.');

-- 6. Languages
INSERT INTO Language (name) VALUES
                                ('English'),
                                ('Italian'),
                                ('Spanish');

-- 7. Workers
INSERT INTO Worker (name, surname) VALUES
                                       ('Jon', 'Chu'),
                                       ('James', 'Gunn'),
                                       ('Christopher', 'Nolan'),
                                       ('Denis', 'Villeneuve'),
                                       ('Jack', 'Black'),
                                       ('Ariana', 'Grande');

-- 8. Link Categories using Subqueries
INSERT INTO HasCategory (movie_id, category_id) VALUES
                                                    ((SELECT movie_id FROM Movie WHERE title = 'Wicked: For Good'), (SELECT category_id FROM Category WHERE name = 'Home Premiere')),
                                                    ((SELECT movie_id FROM Movie WHERE title = 'Project Hail Mary'), (SELECT category_id FROM Category WHERE name = 'Home Premiere')),
                                                    ((SELECT movie_id FROM Movie WHERE title = 'Oppenheimer'), (SELECT category_id FROM Category WHERE name = 'Must-See')),
                                                    ((SELECT movie_id FROM Movie WHERE title = 'The Super Mario Bros. Movie'), (SELECT category_id FROM Category WHERE name = 'Kids & Family')),
                                                    ((SELECT movie_id FROM Movie WHERE title = 'Sing 2'), (SELECT category_id FROM Category WHERE name = 'Movie Deals'));

-- 9. Link Credits (Directors and Actors) using Subqueries
INSERT INTO Credit (movie_id, worker_id, role_id) VALUES
                                                      -- Directors
                                                      ((SELECT movie_id FROM Movie WHERE title = 'Wicked: For Good'), (SELECT worker_id FROM Worker WHERE surname = 'Chu'), (SELECT role_id FROM MovieRole WHERE name = 'Director')),
                                                      ((SELECT movie_id FROM Movie WHERE title = 'Superman'), (SELECT worker_id FROM Worker WHERE surname = 'Gunn'), (SELECT role_id FROM MovieRole WHERE name = 'Director')),
                                                      ((SELECT movie_id FROM Movie WHERE title = 'Oppenheimer'), (SELECT worker_id FROM Worker WHERE surname = 'Nolan'), (SELECT role_id FROM MovieRole WHERE name = 'Director')),
                                                      ((SELECT movie_id FROM Movie WHERE title = 'Dune: Part Two'), (SELECT worker_id FROM Worker WHERE surname = 'Villeneuve'), (SELECT role_id FROM MovieRole WHERE name = 'Director')),
                                                      -- Actors
                                                      ((SELECT movie_id FROM Movie WHERE title = 'A Minecraft Movie'), (SELECT worker_id FROM Worker WHERE surname = 'Black'), (SELECT role_id FROM MovieRole WHERE name = 'Actor')),
                                                      ((SELECT movie_id FROM Movie WHERE title = 'Wicked: For Good'), (SELECT worker_id FROM Worker WHERE surname = 'Grande'), (SELECT role_id FROM MovieRole WHERE name = 'Actor'));

-- 10. Additional Linkage (Using direct IDs)
INSERT INTO HasGenre (movie_id, genre_id) VALUES
                                              ((SELECT movie_id FROM Movie WHERE title = 'Wicked: For Good'), (SELECT genre_id FROM Genre WHERE name = 'Musical')),
                                              ((SELECT movie_id FROM Movie WHERE title = 'Wicked: For Good'), (SELECT genre_id FROM Genre WHERE name = 'Fantasy')),
                                              ((SELECT movie_id FROM Movie WHERE title = 'A Minecraft Movie'), (SELECT genre_id FROM Genre WHERE name = 'Action')),
                                              ((SELECT movie_id FROM Movie WHERE title = 'A Minecraft Movie'), (SELECT genre_id FROM Genre WHERE name = 'Adventure')),
                                              ((SELECT movie_id FROM Movie WHERE title = 'Oppenheimer'), (SELECT genre_id FROM Genre WHERE name = 'Thriller'));

INSERT INTO Audio (movie_id, lang) VALUES
    ((SELECT movie_id FROM Movie WHERE title = 'Wicked: For Good'), (SELECT lang_id FROM Language WHERE name = 'English'));

INSERT INTO Subtitle (movie_id, lang) VALUES
                                          ((SELECT movie_id FROM Movie WHERE title = 'Wicked: For Good'), (SELECT lang_id FROM Language WHERE name = 'English')),
                                          ((SELECT movie_id FROM Movie WHERE title = 'Wicked: For Good'), (SELECT lang_id FROM Language WHERE name = 'Italian')),
                                          ((SELECT movie_id FROM Movie WHERE title = 'Wicked: For Good'), (SELECT lang_id FROM Language WHERE name = 'Spanish'));

INSERT INTO UserRole (description, created, last_update, "isActive") VALUES 
    ('regular user', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

INSERT INTO AppUser (password, email, first_name, last_name, role, created, last_update, "isActive") VALUES 
    ('12345678', 'prova@gmail.com', 'prova', 'prova',
    (SELECT id FROM UserRole WHERE description = 'regular user'),
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

INSERT INTO Likes ("user", movie, hasLiked) VALUES
    ((SELECT id FROM AppUser WHERE email = 'prova@gmail.com'), (SELECT movie_id FROM Movie WHERE title = 'Wicked: For Good'), 1),
    ((SELECT id FROM AppUser WHERE email = 'prova@gmail.com'), (SELECT movie_id FROM Movie WHERE title = 'Project Hail Mary'), 1),
    ((SELECT id FROM AppUser WHERE email = 'prova@gmail.com'), (SELECT movie_id FROM Movie WHERE title = 'Superman'), 1);
