package vn.rikkei.cinemabox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

/**
 * Test cho các tình huống khó của API đặt vé.
 * - Thanh toán bị từ chối → dữ liệu được hoàn tác (available_seats không đổi, booking không được tạo).
 * - Đặt vé đồng thời → không bao giờ bán vượt số ghế.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookingTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Test: thanh toán bị từ chối (amount > 1.000.000) → rollback, available_seats không giảm.
     * FakePaymentGateway từ chối khi amount > 1_000_000. Suất chiếu 1 có price=120000, quantity=9 → 1.080.000 > hạn mức.
     */
    @Test
    void thanhToanThatBai_DuLieuDuocHoanTac() throws Exception {
        // Lấy suất chiếu id=1, ghi lại available_seats trước
        Showtime before = showtimeRepository.findById(1L).orElseThrow();
        int seatsBefore = before.getAvailableSeats();

        // Đặt 9 vé * 120.000 = 1.080.000 > hạn mức 1.000.000 → thanh toán bị từ chối
        String body = """
                {"customerId": 1, "showtimeId": 1, "quantity": 9}
                """;

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is(402)); // PAYMENT_REQUIRED

        // Kiểm tra available_seats không thay đổi (rollback)
        Showtime after = showtimeRepository.findById(1L).orElseThrow();
        assertEquals(seatsBefore, after.getAvailableSeats(),
                "Thanh toán thất bại phải hoàn tác: số ghế phải trở về giá trị ban đầu");
    }

    /**
     * Test: đặt vé thành công trong giới hạn hạn mức thanh toán.
     */
    @Test
    void datVeThanhCong() throws Exception {
        String body = """
                {"customerId": 1, "showtimeId": 2, "quantity": 1}
                """;
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.paymentRef").isNotEmpty());
    }

    /**
     * Test: không còn đủ ghế → 409 NOT_ENOUGH_SEATS.
     */
    @Test
    void khongDuGhe_Tra409() throws Exception {
        // Suất chiếu có available_seats nhỏ, đặt nhiều hơn
        // Tìm suất chiếu với available_seats thấp nhất
        List<Showtime> all = showtimeRepository.findAll();
        Showtime small = all.stream()
                .filter(s -> s.getAvailableSeats() < 1000)
                .findFirst()
                .orElse(all.get(0));

        String body = String.format(
                "{\"customerId\": 1, \"showtimeId\": %d, \"quantity\": %d}",
                small.getId(),
                small.getAvailableSeats() + 100);

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("NOT_ENOUGH_SEATS"));
    }

    /**
     * Test đồng thời: nhiều luồng đặt cùng suất chiếu, không bán vượt ghế.
     * Dùng suất chiếu id=3 (hoặc bất kỳ).
     */
    @Test
    void datVeDongThoai_KhongBanVuotGhe() throws Exception {
        // Tìm showtime có đủ ghế để test
        Showtime showtime = showtimeRepository.findAll().stream()
                .filter(s -> s.getAvailableSeats() >= 5)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không có suất chiếu đủ ghế để test"));

        int initialSeats = showtime.getAvailableSeats();
        long showtimeId = showtime.getId();

        // Gửi (initialSeats + 5) request song song, mỗi request đặt 1 vé
        int totalRequests = initialSeats + 5;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<Future<Integer>> futures = new ArrayList<>();

        for (int i = 0; i < totalRequests; i++) {
            futures.add(executor.submit(() -> {
                try {
                    String body = String.format(
                            "{\"customerId\": 1, \"showtimeId\": %d, \"quantity\": 1}", showtimeId);
                    MvcResult result = mvc.perform(post("/api/bookings")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(body))
                            .andReturn();
                    return result.getResponse().getStatus();
                } catch (Exception e) {
                    return 500;
                }
            }));
        }

        executor.shutdown();

        int confirmed = 0;
        int rejected = 0;
        for (Future<Integer> f : futures) {
            int status = f.get();
            if (status == 201) confirmed++;
            else if (status == 409) rejected++;
        }

        // Số vé CONFIRMED không được vượt quá số ghế ban đầu
        assertTrue(confirmed <= initialSeats,
                "Số vé đặt thành công (" + confirmed + ") không được vượt số ghế ban đầu (" + initialSeats + ")");

        // Kiểm tra available_seats sau khi xong
        Showtime after = showtimeRepository.findById(showtimeId).orElseThrow();
        assertTrue(after.getAvailableSeats() >= 0, "available_seats không được âm");
        assertEquals(initialSeats, after.getAvailableSeats() + confirmed,
                "Số ghế ban đầu = ghế còn lại + vé CONFIRMED");
    }
}

