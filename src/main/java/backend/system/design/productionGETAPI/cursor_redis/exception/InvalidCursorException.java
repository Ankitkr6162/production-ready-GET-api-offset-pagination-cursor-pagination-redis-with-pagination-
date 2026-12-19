package backend.system.design.productionGETAPI.cursor_redis.exception;


public class InvalidCursorException extends RuntimeException {

    public InvalidCursorException(String message) {
        super(message);
    }
}
