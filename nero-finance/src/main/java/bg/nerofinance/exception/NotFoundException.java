package bg.nerofinance.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String what, Long id) {
        super(what + " с id " + id + " не е намерен");
    }
}
