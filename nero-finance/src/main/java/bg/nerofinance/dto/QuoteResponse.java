package bg.nerofinance.dto;

import java.math.BigDecimal;

/** Резултат от кредитния калкулатор - колко ще плаща клиентът. */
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
