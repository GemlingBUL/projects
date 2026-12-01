package bg.nerofinance.dto;

import java.math.BigDecimal;

public record QuoteResponse(
        Long productId,
        String productName,
        BigDecimal amount,
        int termMonths,
        BigDecimal annualInterestRate,
        String promotionName,
        BigDecimal monthlyPayment,
        BigDecimal totalToRepay
) {
}
