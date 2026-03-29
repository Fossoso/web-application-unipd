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