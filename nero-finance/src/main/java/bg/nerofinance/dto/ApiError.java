package bg.nerofinance.dto;

import java.time.LocalDateTime;
import java.util.Map;

/** Единен формат на всички грешки, които API-то връща. */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors
) {
    public static ApiError of(int status, String error, String message) {
        return new ApiError(LocalDateTime.now(), status, error, message, Map.of());
    }
}
