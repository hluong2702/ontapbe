package vn.rikkei.cinemabox.common;

/** Email/unique field đã tồn tại. GlobalExceptionHandler chuyển thành 409 CONFLICT. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}

