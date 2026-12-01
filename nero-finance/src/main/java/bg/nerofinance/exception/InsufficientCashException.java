package bg.nerofinance.exception;

import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

public class InsufficientCashException extends BusinessException {
    public InsufficientCashException(BigDecimal needed, BigDecimal available) {
        super("Недостатъчна наличност в касата: нужни " + needed + " EUR, налични " + available + " EUR",
                HttpStatus.CONFLICT);
    }
}
