-- Dữ liệu mẫu CinemaBox
INSERT INTO movies (title, genre, duration_min, age_rating, release_date) VALUES
('Biệt Đội Sấm Sét', 'ACTION', 130, 'T16', '2026-11-01'),
('Vùng Đất Của Những Người Dũng Cảm', 'DRAMA', 115, 'T13', '2026-10-15'),
('Ngôi Nhà Ma Ám', 'HORROR', 100, 'T18', '2026-11-10'),
('Chú Khỉ Siêu Nhân', 'ANIMATION', 90, 'P', '2026-11-20'),
('Chuyện Tình Mùa Hè', 'DRAMA', 105, 'T13', '2026-10-01'),
('Thần Điêu Đại Hiệp', 'ACTION', 140, 'T16', '2026-11-05'),
('Cười Vỡ Bụng', 'COMEDY', 95, 'T13', '2026-11-15');

INSERT INTO rooms (name, total_seats) VALUES
('Phòng 1', 100),
('Phòng 2', 80),
('Phòng 3', 120),
('Phòng VIP', 50);

INSERT INTO showtimes (movie_id, room_id, start_time, price, available_seats) VALUES
(1, 1, '2026-12-05 10:00:00', 120000, 60),
(1, 2, '2026-12-05 13:00:00', 120000, 25),
(2, 1, '2026-12-05 11:00:00', 100000, 50),
(3, 3, '2026-12-05 09:00:00', 110000, 20),
(4, 4, '2026-12-05 14:00:00', 150000, 30),
(5, 2, '2026-12-05 16:00:00', 90000, 10),
(6, 1, '2026-12-06 10:00:00', 130000, 80),
(7, 3, '2026-12-05 19:00:00', 95000, 5);

INSERT INTO customers (full_name, email, phone, member_level, created_at) VALUES
('An Nguyễn', 'an.nguyen@example.com', '0901234567', 'GOLD', '2026-01-10 08:00:00'),
('Bình Trần', 'binh.tran@example.com', '0912345678', 'STANDARD', '2026-02-15 09:00:00'),
('Chi Lê', 'chi.le@example.com', '0923456789', 'STANDARD', '2026-03-20 10:00:00'),
('Dung Phạm', 'dung.pham@example.com', null, 'GOLD', '2026-04-05 11:00:00');

INSERT INTO bookings (customer_id, showtime_id, quantity, total_amount, status, payment_ref, created_at) VALUES
(1, 1, 2, 240000, 'CONFIRMED', 'PAY-ABCD1234', '2026-11-20 10:00:00'),
(1, 3, 1, 100000, 'CONFIRMED', 'PAY-EFGH5678', '2026-11-21 11:00:00'),
(2, 2, 3, 360000, 'CONFIRMED', 'PAY-IJKL9012', '2026-11-22 12:00:00'),
(3, 4, 2, 220000, 'CONFIRMED', 'PAY-MNOP3456', '2026-11-23 13:00:00'),
(1, 5, 1, 150000, 'CANCELLED', null, '2026-11-24 14:00:00'),
(4, 6, 2, 180000, 'CONFIRMED', 'PAY-QRST7890', '2026-11-25 15:00:00'),
(2, 1, 1, 120000, 'CONFIRMED', 'PAY-UVWX1234', '2026-11-26 16:00:00');

