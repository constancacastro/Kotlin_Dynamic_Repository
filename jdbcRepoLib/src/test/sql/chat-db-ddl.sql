-- Enum for Permission
CREATE TYPE permission AS ENUM ('READ_ONLY', 'READ_WRITE');

-- Enum for ChannelType
CREATE TYPE channel_type AS ENUM ('PUBLIC', 'PRIVATE');

-- User table
CREATE TABLE users
(
    id        SERIAL PRIMARY KEY,
    name      VARCHAR(255)        NOT NULL,
    email     VARCHAR(255) UNIQUE NOT NULL,
    birthdate DATE                NOT NULL
);

-- Channel table
CREATE TABLE channels
(
    name                   VARCHAR(32) PRIMARY KEY,
    type                   channel_type NOT NULL,
    created_at             BIGINT       NOT NULL,
    is_archived            BOOLEAN      NOT NULL DEFAULT FALSE,
    max_message_length     INT          NOT NULL CHECK (max_message_length > 0),
    max_members            INT          NOT NULL CHECK (max_members > 0),
    is_read_only           BOOLEAN      NOT NULL DEFAULT FALSE,
    last_message_timestamp BIGINT
);

-- Message table
CREATE TABLE messages
(
    id           SERIAL PRIMARY KEY,
    content      TEXT        NOT NULL,
    timestamp    BIGINT      NOT NULL,
    user_id      INT         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    channel_name VARCHAR(32) NOT NULL REFERENCES channels (name) ON DELETE CASCADE
);

-- Member table
CREATE TABLE members
(
    id           SERIAL PRIMARY KEY,
    user_id      INT         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    channel_name VARCHAR(32) NOT NULL REFERENCES channels (name) ON DELETE CASCADE,
    permission   permission  NOT NULL,
    UNIQUE (user_id, channel_name) -- Ensures a user is a member only once per channel
);


----------------------------------------------------------------------------------------

-- Create enum types
CREATE TYPE cuisine_type AS ENUM (
    'ITALIAN',
    'FRENCH',
    'JAPANESE',
    'MEXICAN',
    'INDIAN',
    'CHINESE',
    'AMERICAN',
    'OTHER'
);

CREATE TYPE dish_category AS ENUM (
    'APPETIZER',
    'MAIN_COURSE',
    'DESSERT',
    'SIDE_DISH',
    'BEVERAGE'
);

-- Create Chef table
CREATE TABLE chefs (
                       id SERIAL PRIMARY KEY,
                       name VARCHAR(100) NOT NULL,
                       specialty VARCHAR(100),
                       experience_years INTEGER CHECK (experience_years >= 0),
                       cuisine_type cuisine_type NOT NULL
);

-- Create Dish table with association to Chef
CREATE TABLE dishes (
                        id SERIAL PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        description TEXT,
                        price DECIMAL(10, 2) CHECK (price >= 0),
                        category dish_category NOT NULL,
                        chef_id INTEGER NOT NULL,
                        FOREIGN KEY (chef_id) REFERENCES chefs(id) ON DELETE CASCADE
);

-- Create Restaurant table
CREATE TABLE restaurants (
                             id SERIAL PRIMARY KEY,
                             name VARCHAR(100) NOT NULL,
                             address TEXT NOT NULL
);

-- Create Menu table
CREATE TABLE menus (
                       id SERIAL PRIMARY KEY,
                       name VARCHAR(100) NOT NULL,
                       restaurant_id INTEGER NOT NULL,
                       FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE
);

-- Create junction table for Menu-Dish many-to-many relationship
CREATE TABLE menu_dishes (
                             menu_id INTEGER NOT NULL,
                             dish_id INTEGER NOT NULL,
                             PRIMARY KEY (menu_id, dish_id),
                             FOREIGN KEY (menu_id) REFERENCES menus(id) ON DELETE CASCADE,
                             FOREIGN KEY (dish_id) REFERENCES dishes(id) ON DELETE CASCADE
);