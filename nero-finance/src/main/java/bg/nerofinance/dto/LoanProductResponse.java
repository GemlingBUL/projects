package bg.nerofinance.dto;

import java.math.BigDecimal;

public record LoanProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        int minTermMonths,
        int maxTermMonths,
        BigDecimal annualInterestRate,
        boolean active
) {
}
