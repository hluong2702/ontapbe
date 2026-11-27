package vn.rikkei.cinemabox.showtime;

import java.time.LocalDateTime;

/** DTO cho GET /api/showtimes/{id} */
public record ShowtimeResponse(
        Long id,
        Long movieId,
        String movieTitle,
        String roomName,
        LocalDateTime startTime,
        Long price,
        Integer availableSeats) {

    public static ShowtimeResponse from(Showtime s) {
        return new ShowtimeResponse(
                s.getId(),
                s.getMovie().getId(),
                s.getMovie().getTitle(),
                s.getRoom().getName(),
                s.getStartTime(),
                s.getPrice(),
                s.getAvailableSeats());
    }
}

