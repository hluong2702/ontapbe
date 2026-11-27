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
