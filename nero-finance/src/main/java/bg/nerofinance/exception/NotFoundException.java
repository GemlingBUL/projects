package bg.nerofinance.exception;

/** Търсеният обект не съществува -> HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String what, Long id) {
        super(what + " с id " + id + " не е намерен");
    }
}
