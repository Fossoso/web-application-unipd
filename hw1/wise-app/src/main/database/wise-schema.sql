CREATE TYPE transaction_type AS ENUM (
    'rent',
    'extension',
    'refund'
    );

CREATE TABLE AppUser
(
    "id"          int PRIMARY KEY,
    "username"    varchar,
    "password"    varchar,
    "email"       varchar,
    "first_name"  varchar,
    "last_name"   varchar,
    "role"        int,
    "created"     timestamp,
    "last_update" timestamp,
    "isActive"    boolean
);

CREATE TABLE Likes
(
    "user"     int,
    "movie"    int,
    "hasLiked" int,
    PRIMARY KEY ("user", "movie")
);

CREATE TABLE UserRole
(
    "id"          int PRIMARY KEY,
    "description" varchar,
    "created"     timestamp,
    "last_update" timestamp,
    "isActive"    boolean
);

CREATE TABLE Rent
(
    "id"       int PRIMARY KEY,
    "user"     int,
    "movie"    int,
    "checkout" timestamp,
    "isActive" boolean
);

CREATE TABLE Rent_Expiration
(
    "id"         int PRIMARY KEY,
    "rent"       int,
    "expiration" timestamp,
    "created"    timestamp
);

CREATE TABLE Transactions
(
    "id"      int PRIMARY KEY,
    "rent"    int,
    "amount"  real,
    "type"    transaction_type,
    "created" timestamp
);


-- DRAFT FOR DB CHECK!!!!!
CREATE TABLE DB_CHECKS (
  id SERIAL PRIMARY KEY,
  timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- MOVIE FLOWS
CREATE TABLE Movie (
  movie_id SERIAL PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  synopsis TEXT NOT NULL,
  release_year INT NOT NULL,
  running_time INT NOT NULL,
  rating INT NOT NULL,
  base_price_eur REAL NOT NULL,
  poster_pic VARCHAR(150) NOT NULL,
  -- https://www.youtube.com/embed/{trailer}
  trailer VARCHAR(150)
);

CREATE TABLE Genre (
  genre_id SERIAL PRIMARY KEY,
  name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE HasGenre (
  movie_id INT,
  genre_id INT,
  PRIMARY KEY (movie_id, genre_id)
);

CREATE TABLE AgeRating (
  rating_id SERIAL PRIMARY KEY,
  name VARCHAR(50) UNIQUE NOT NULL,
  description TEXT NOT NULL
);

CREATE TABLE Language (
  lang_id SERIAL PRIMARY KEY,
  name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE Audio (
  movie_id INT,
  lang INT,
  PRIMARY KEY (movie_id, lang)
);

CREATE TABLE Subtitle (
  movie_id INT,
  lang INT,
  PRIMARY KEY (movie_id, lang)
);

CREATE TABLE Worker (
  worker_id SERIAL PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  surname VARCHAR(50) NOT NULL
);

CREATE TABLE MovieRole (
  role_id SERIAL PRIMARY KEY,
  name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE Credit (
  movie_id INT,
  worker_id INT,
  role_id INT,
  PRIMARY KEY (movie_id, worker_id, role_id)
);

CREATE TABLE Category (
  category_id SERIAL PRIMARY KEY,
  name VARCHAR(100) UNIQUE NOT NULL,
  description TEXT NOT NULL
);

CREATE TABLE HasCategory (
  movie_id INT,
  category_id INT,
  PRIMARY KEY (movie_id, category_id)
);

ALTER TABLE Movie ADD FOREIGN KEY (rating) REFERENCES AgeRating (rating_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE HasGenre ADD FOREIGN KEY (movie_id) REFERENCES Movie (movie_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE HasGenre ADD FOREIGN KEY (genre_id) REFERENCES Genre (genre_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE Credit ADD FOREIGN KEY (movie_id) REFERENCES Movie (movie_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE Credit ADD FOREIGN KEY (worker_id) REFERENCES Worker (worker_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE Credit ADD FOREIGN KEY (role_id) REFERENCES MovieRole (role_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE HasCategory ADD FOREIGN KEY (movie_id) REFERENCES Movie (movie_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE HasCategory ADD FOREIGN KEY (category_id) REFERENCES Category (category_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE Audio ADD FOREIGN KEY (movie_id) REFERENCES Movie (movie_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE Audio ADD FOREIGN KEY (lang) REFERENCES Language (lang_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE Subtitle ADD FOREIGN KEY (movie_id) REFERENCES Movie (movie_id) DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE Subtitle ADD FOREIGN KEY (lang) REFERENCES Language (lang_id) DEFERRABLE INITIALLY IMMEDIATE;
