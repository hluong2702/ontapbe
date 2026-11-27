# Bài làm – CinemaBox

## Thông tin sinh viên
- **Họ tên:** 
- **Lớp:** 
- **Email:** 
- **Repository:** 

---

## 4.1 Tầng Intern

### 4.1.1 Phim hành động (i1_phim_hanh_dong.sql)
- [x] Hoàn thành

### 4.1.2 Suất chiếu ngày 05/12/2026 (i2_suat_chieu_05_12.sql)
- [x] Hoàn thành

### 4.1.3 Vé đã xác nhận của khách (i3_ve_cua_khach.sql)
- [x] Hoàn thành

### 4.1.4 GET /api/showtimes/{id}
- [x] Hoàn thành – Controller, Service, DTO ShowtimeResponse (6 trường), 404 NOT_FOUND đúng định dạng

---

## 4.2 Tầng Fresher

### 4.2.1 Bảng reviews (f1_reviews.sql)
- [x] Hoàn thành – PRIMARY KEY, FOREIGN KEY, CHECK rating 1-5, UNIQUE(customer_id, movie_id), DEFAULT CURRENT_TIMESTAMP

### 4.2.2 Doanh thu theo phim (f2_doanh_thu_theo_phim.sql)
- [x] Hoàn thành – LEFT JOIN, COALESCE, GROUP BY, ORDER BY doanh_thu DESC

### 4.2.3 Khách chi tiêu cao (f3_khach_chi_tieu_cao.sql)
- [x] Hoàn thành – JOIN, GROUP BY, HAVING >= 500000, ORDER BY tong_chi_tieu DESC

### 4.2.4 API khách hàng
- [x] POST /api/customers – 201 Created, 400 VALIDATION_FAILED, 409 CONFLICT
- [x] GET /api/customers/{id} – 200 OK, 404 NOT_FOUND
- [x] GET /api/customers?page=0&size=10 – PageResponse, page >= 0, size 1..50

---

## 4.3 Tầng Junior

### 4.3.1 POST /api/bookings
- [x] Hoàn thành

### 4.3.2 Chống bán vượt ghế khi concurrent
**Cách làm:** Dùng `UPDATE showtimes SET available_seats = available_seats - qty WHERE id = ? AND available_seats >= qty` – lệnh UPDATE nguyên tử của database đảm bảo tính serializable cho phép trừ ghế. Nếu `affected = 0` → trả 409 NOT_ENOUGH_SEATS. Transaction rollback khi thanh toán lỗi → ghế tự trả lại.

**Kiểm chứng:** Test `datVeDongThoai_KhongBanVuotGhe` gửi (initialSeats + 5) request song song, kiểm tra confirmed ≤ initialSeats và available_seats ≥ 0.

### 4.3.3 Test tự động
- `thanhToanThatBai_DuLieuDuocHoanTac` – thanh toán từ chối → available_seats không đổi (rollback hoạt động)
- `datVeThanhCong` – đặt vé hợp lệ → 201, paymentRef không rỗng
- `khongDuGhe_Tra409` – số vé > ghế còn → 409 NOT_ENOUGH_SEATS
- `datVeDongThoai_KhongBanVuotGhe` – nhiều luồng song song → không bán vượt ghế

### 4.3.4 Phần nâng cao
- [x] a) POST /api/bookings/{id}/cancel – huỷ CONFIRMED, trả ghế lại, 409 INVALID_STATE nếu không phải CONFIRMED
- [x] b) CHECK (available_seats >= 0) trong schema.sql
- [x] c) Test đồng thời: `datVeDongThoai_KhongBanVuotGhe`

### 4.3.5 Nhật ký dùng AI
**AI được dùng ở Pha 2.**

| # | Hỏi AI | AI gợi ý | Quyết định |
|---|--------|----------|------------|
| 1 | Cách chống oversell concurrent trong Spring/H2 | Dùng `@Lock(PESSIMISTIC_WRITE)` hoặc UPDATE atomic | Chọn UPDATE atomic vì không cần lock level cao, H2 hỗ trợ tốt |
| 2 | Cách rollback khi PaymentFailedException | Spring @Transactional tự rollback khi RuntimeException | Giữ nguyên, kiểm chứng bằng test `thanhToanThatBai_DuLieuDuocHoanTac` |

**Kiểm chứng:** Chạy `./gradlew test`, tất cả test xanh. Đặc biệt `thanhToanThatBai_DuLieuDuocHoanTac` xác nhận available_seats không đổi sau khi thanh toán thất bại.

