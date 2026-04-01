INSERT INTO AgeRating (name, description) VALUES ('PG', 'Some material may not be suitable for children.');

INSERT INTO Genre (name) 
VALUES 
  ('Action'),
  ('Adventure'),
  ('Comedy'),
  ('Family'),
  ('Fantasy');

INSERT INTO Language (name) 
VALUES 
  ('English'),
  ('Italian'),
  ('Spanish');

INSERT INTO Worker (name, surname) VALUES ('Jack', 'Black');

INSERT INTO MovieRole (name) VALUES ('Actor');

INSERT INTO Movie (title, synopsis, release_year, running_time, rating, base_price_eur, poster_pic, trailer) VALUES ('A Minecraft Movie', 'Four misfits are suddenly pulled through a mysterious portal into a bizarre cubic wonderland that thrives on imagination. To get back home they''ll have to master this world while embarking on a quest with an unexpected expert crafter.', 2025, 101, 1, 4.99, 'poster_minecraft.jpg', 'wJO_vIDZn-I');

INSERT INTO HasGenre (movie_id, genre_id) 
VALUES 
  (1, 1),
  (1, 2),
  (1, 3),
  (1, 4),
  (1, 5);

INSERT INTO Audio (movie_id, lang) 
VALUES 
  (1, 1);

INSERT INTO Subtitle (movie_id, lang) 
VALUES 
  (1, 1),
  (1, 2),
  (1, 3);

INSERT INTO Credit (movie_id, worker_id, role_id) VALUES (1, 1, 1);
