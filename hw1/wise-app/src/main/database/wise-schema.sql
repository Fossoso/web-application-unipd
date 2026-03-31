-- DRAFT FOR USER/RENT FLOWS!!!!!
CREATE TYPE "transaction_type" AS ENUM (
  'rent',
  'extension',
  'refund'
);

CREATE TABLE "User"
(
    "id"          int PRIMARY KEY,
    "username"    varchar,
    "password"    varchar,
    "profile_pic" varchar,
    "bio"         varchar,
    "email"       varchar,
    "first_name"  varchar,
    "last_name"   varchar,
    "isPublic"    boolean,
    "role"        int,
    "created"     datetime,
    "last_update" datetime,
    "isActive"    boolean
);

CREATE TABLE "UserRole"
(
    "id"          int PRIMARY KEY,
    "description" varchar,
    "created"     datetime,
    "last_update" datetime,
    "isActive"    boolean
);

CREATE TABLE "Rent"
(
    "id"       int PRIMARY KEY,
    "user"     int,
    "movie"    int,
    "checkout" datetime,
    "isActive" boolean
);

CREATE TABLE "Rent_Expiration"
(
    "id"         int PRIMARY KEY,
    "rent"       int,
    "expiration" datetime,
    "created"    datetime
);

CREATE TABLE "Transactions"
(
    "id"      int PRIMARY KEY,
    "rent"    int,
    "amount"  real,
    "type"    transaction_type,
    "created" datetime
);

-- MOVIE FLOWS
CREATE TABLE "Movie" (
  "movie_id" INT PRIMARY KEY,
  "title" varchar,
  "synopsis" text,
  "release_year" int,
  "running_time" int,
  "rating" int,
  "base_price_eur" real,
  "poster_pic" varchar,
  "trailer" varchar
);

CREATE TABLE "Genre" (
  "genre_id" INT PRIMARY KEY,
  "name" varchar
);

CREATE TABLE "HasGenre" (
  "movie_id" int,
  "genre_id" int,
  PRIMARY KEY ("movie_id", "genre_id")
);

CREATE TABLE AgeRating (
  rating_id SERIAL PRIMARY KEY,
  name VARCHAR(50) UNIQUE NOT NULL,
  description TEXT NOT NULL
);

CREATE TABLE "Language" (
  "lang_id" int PRIMARY KEY,
  "name" varchar
);

CREATE TABLE "Dub" (
  "movie_id" int,
  "lang" int,
  PRIMARY KEY ("movie_id", "lang")
);

CREATE TABLE "Subtitle" (
  "movie_id" int,
  "lang" int,
  PRIMARY KEY ("movie_id", "lang")
);

CREATE TABLE "Worker" (
  "worker_id" int PRIMARY KEY,
  "name" varchar,
  "surname" varchar
);

CREATE TABLE "MovieRole" (
  "role_id" INT PRIMARY KEY,
  "name" varchar
);

CREATE TABLE "Credit" (
  "movie_id" int,
  "worker_id" int,
  "role_id" int,
  PRIMARY KEY ("movie_id", "worker_id", "role_id")
);

CREATE TABLE "Category" (
  "category_id" int PRIMARY KEY,
  "name" varchar,
  "description" text
);

CREATE TABLE "HasCategory" (
  "movie_id" int,
  "category_id" int,
  PRIMARY KEY ("movie_id", "category_id")
);

ALTER TABLE "Movie" ADD FOREIGN KEY ("rating") REFERENCES "AgeRating" ("rating_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "HasGenre" ADD FOREIGN KEY ("movie_id") REFERENCES "Movie" ("movie_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "HasGenre" ADD FOREIGN KEY ("genre_id") REFERENCES "Genre" ("genre_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "Credit" ADD FOREIGN KEY ("movie_id") REFERENCES "Movie" ("movie_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "Credit" ADD FOREIGN KEY ("worker_id") REFERENCES "Worker" ("worker_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "Credit" ADD FOREIGN KEY ("role_id") REFERENCES "MovieRole" ("role_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "HasCategory" ADD FOREIGN KEY ("movie_id") REFERENCES "Movie" ("movie_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "HasCategory" ADD FOREIGN KEY ("category_id") REFERENCES "Category" ("category_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "Dub" ADD FOREIGN KEY ("movie_id") REFERENCES "Movie" ("movie_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "Dub" ADD FOREIGN KEY ("lang") REFERENCES "Language" ("lang_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "Subtitle" ADD FOREIGN KEY ("movie_id") REFERENCES "Movie" ("movie_id") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "Subtitle" ADD FOREIGN KEY ("lang") REFERENCES "Language" ("lang_id") DEFERRABLE INITIALLY IMMEDIATE;
