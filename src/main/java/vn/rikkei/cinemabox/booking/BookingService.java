package vn.rikkei.cinemabox.booking;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.ConflictException;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;
import vn.rikkei.cinemabox.customer.Customer;
import vn.rikkei.cinemabox.customer.CustomerRepository;
import vn.rikkei.cinemabox.payment.PaymentFailedException;
import vn.rikkei.cinemabox.payment.PaymentGateway;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeBookingRepository showtimeBookingRepository;
    private final CustomerRepository customerRepository;
    private final PaymentGateway paymentGateway;

    public BookingService(BookingRepository bookingRepository,
                          ShowtimeRepository showtimeRepository,
                          ShowtimeBookingRepository showtimeBookingRepository,
                          CustomerRepository customerRepository,
                          PaymentGateway paymentGateway) {
        this.bookingRepository = bookingRepository;
        this.showtimeRepository = showtimeRepository;
        this.showtimeBookingRepository = showtimeBookingRepository;
        this.customerRepository = customerRepository;
        this.paymentGateway = paymentGateway;
    }

    /**
     * Đặt vé an toàn khi nhiều người cùng lúc:
     * 1. Dùng UPDATE với điều kiện available_seats >= qty để trừ ghế nguyên tử.
     * 2. Nếu trừ thành công (affected = 1), lưu Booking.
     * 3. Gọi thanh toán; nếu thất bại, ném exception để Spring rollback toàn bộ transaction.
     */
    @Transactional
    public BookingResponse book(BookingRequest req) {
        Customer customer = customerRepository.findById(req.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + req.customerId()));

        Showtime showtime = showtimeRepository.findById(req.showtimeId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy suất chiếu id=" + req.showtimeId()));

        // Trừ ghế nguyên tử – chống bán vượt ghế khi concurrent
        int affected = showtimeBookingRepository.decrementSeats(showtime.getId(), req.quantity());
        if (affected == 0) {
            throw new ConflictException("NOT_ENOUGH_SEATS: Suất chiếu không còn đủ " + req.quantity() + " ghế trống");
        }

        long totalAmount = showtime.getPrice() * req.quantity();

        // Thanh toán; PaymentFailedException → Spring rollback (trả lại ghế)
        String paymentRef = paymentGateway.charge(customer.getId(), totalAmount);

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setShowtime(showtime);
        booking.setQuantity(req.quantity());
        booking.setTotalAmount(totalAmount);
        booking.setStatus("CONFIRMED");
        booking.setPaymentRef(paymentRef);
        booking = bookingRepository.save(booking);

        return BookingResponse.from(booking);
    }

    /**
     * Huỷ vé CONFIRMED: vé → CANCELLED, trả ghế lại suất chiếu.
     * 4.3.4 a) POST /api/bookings/{id}/cancel
     */
    @Transactional
    public BookingResponse cancel(Long id) {
        Booking booking = bookingRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vé id=" + id));

        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new ConflictException("INVALID_STATE: Vé không ở trạng thái CONFIRMED");
        }

        booking.setStatus("CANCELLED");

        Showtime showtime = booking.getShowtime();
        showtime.setAvailableSeats(showtime.getAvailableSeats() + booking.getQuantity());
        showtimeRepository.save(showtime);

        bookingRepository.save(booking);
        return BookingResponse.from(booking);
    }
}

