package vn.rikkei.cinemabox.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.rikkei.cinemabox.showtime.Showtime;

import java.util.Optional;

public interface ShowtimeBookingRepository extends JpaRepository<Showtime, Long> {

    @Modifying
    @Query("UPDATE Showtime s SET s.availableSeats = s.availableSeats - :qty WHERE s.id = :id AND s.availableSeats >= :qty")
    int decrementSeats(@Param("id") Long id, @Param("qty") int qty);
}

