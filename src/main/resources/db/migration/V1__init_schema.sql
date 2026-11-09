CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TYPE user_role AS ENUM ('USER', 'ADMIN', 'MANAGER');
CREATE TYPE voucher_status AS ENUM ('PENDING', 'REGISTERED', 'PAID', 'CANCELED');
CREATE TYPE transfer_type AS ENUM ('BUS', 'TRAIN', 'PLANE', 'SHIP', 'PRIVATE_CAR');
CREATE TYPE tour_type AS ENUM ('HEALTH', 'SPORTS', 'LEISURE', 'SAFARI', 'WINE', 'ECO', 'ADVENTURE', 'CULTURAL');
CREATE TYPE hotel_rating AS ENUM ('ONE_STAR', 'TWO_STARS', 'THREE_STARS', 'FOUR_STARS', 'FIVE_STARS');
CREATE TYPE country_type AS ENUM ('UKRAINE', 'TURKEY', 'EGYPT', 'ITALY', 'SPAIN', 'GERMANY', 'GREECE', 'POLAND', 'AUSTRIA', 'FINLAND');
CREATE TYPE hotel_meal_plan AS ENUM ('ROOM_ONLY', 'BED_AND_CHAMPAGNE', 'HALF_BOARD', 'FULL_BOARD', 'ALL_INCLUSIVE', 'BREAKFAST_ONLY', 'SELF_CATERING');

CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,
                       email VARCHAR(255) UNIQUE NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       role user_role NOT NULL DEFAULT 'USER',
                       is_active BOOLEAN NOT NULL DEFAULT true,
                       phone_number VARCHAR(35) UNIQUE,
                       balance DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tours (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       is_available BOOLEAN NOT NULL DEFAULT true,
                       title VARCHAR(255) NOT NULL,
                       price_per_night DECIMAL(10,2) NOT NULL,
                       default_duration_days INTEGER NOT NULL,
                       country country_type NOT NULL,
                       description TEXT NOT NULL,
                       type_of_transfer transfer_type NOT NULL,
                       type_of_tour tour_type NOT NULL,
                       type_of_meal_plan hotel_meal_plan NOT NULL,
                       hotel_rating hotel_rating NOT NULL,
                       photo_name VARCHAR(255),
                       route_path GEOMETRY(Geometry, 4326),
                       max_amount_of_people INTEGER NOT NULL,
                       is_hot BOOLEAN NOT NULL DEFAULT false,
                       hot_discount_percentage DECIMAL(5,2),
                       fixed_start_date DATE,
                       fixed_end_date DATE,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vouchers (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                          tour_id UUID NOT NULL REFERENCES tours(id) ON DELETE CASCADE,
                          status voucher_status NOT NULL DEFAULT 'PENDING',
                          amount_of_people INTEGER NOT NULL,
                          final_price DECIMAL(10,2) NOT NULL,
                          arrival_date DATE NOT NULL,
                          eviction_date DATE NOT NULL,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reviews (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         text TEXT NOT NULL,
                         amount_of_stars INTEGER NOT NULL,
                         user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                         tour_id UUID NOT NULL REFERENCES tours(id) ON DELETE CASCADE,
                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         CONSTRAINT unique_user_tour_review UNIQUE (user_id, tour_id)
);