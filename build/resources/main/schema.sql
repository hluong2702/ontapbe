DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS showtimes;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS movies;
DROP TABLE IF EXISTS rooms;

CREATE TABLE movies (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(150) NOT NULL,
    genre        VARCHAR(20)  NOT NULL,
    duration_min INT          NOT NULL,
    age_rating   VARCHAR(5)   NOT NULL,
    release_date DATE         NOT NULL
);

CREATE TABLE rooms (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50) NOT NULL UNIQUE,
    total_seats INT         NOT NULL
);

CREATE TABLE showtimes (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id        BIGINT   NOT NULL,
    room_id         BIGINT   NOT NULL,
    start_time      DATETIME NOT NULL,
    price           BIGINT   NOT NULL,
    available_seats INT      NOT NULL CHECK (available_seats >= 0),
    FOREIGN KEY (movie_id) REFERENCES movies(id),
    FOREIGN KEY (room_id)  REFERENCES rooms(id)
);

CREATE TABLE customers (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(150) NOT NULL UNIQUE,
    phone        VARCHAR(15),
    member_level VARCHAR(10)  NOT NULL DEFAULT 'STANDARD',
    created_at   DATETIME     NOT NULL
);

CREATE TABLE bookings (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT      NOT NULL,
    showtime_id BIGINT      NOT NULL,
    quantity    INT         NOT NULL,
    total_amount BIGINT     NOT NULL,
    status      VARCHAR(10) NOT NULL,
    payment_ref VARCHAR(50),
    created_at  DATETIME    NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (showtime_id) REFERENCES showtimes(id)
);

CREATE TABLE reviews (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    movie_id    BIGINT NOT NULL,
    rating      INT    NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment     VARCHAR(1000),
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (customer_id, movie_id),
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (movie_id)    REFERENCES movies(id)
);

