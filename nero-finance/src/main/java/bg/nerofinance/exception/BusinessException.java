package bg.nerofinance.exception;

import org.springframework.http.HttpStatus;

/** Нарушено бизнес правило (напр. сума извън лимита на продукта) -> по подразбиране HTTP 400. */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
