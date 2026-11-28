package bg.nerofinance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InstallmentResponse(
        int number,
        LocalDate dueDate,
        BigDecimal amount,
        BigDecimal paidAmount,
        boolean paid
) {
}
