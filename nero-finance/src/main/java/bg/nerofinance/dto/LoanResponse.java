package bg.nerofinance.dto;

import bg.nerofinance.entity.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanResponse(
        Long id,
        Long clientId,
        String clientName,
        Long productId,
        String productName,
        String promotionName,
        BigDecimal amount,
        int termMonths,
        BigDecimal annualInterestRate,
        BigDecimal monthlyPayment,
        BigDecimal totalToRepay,
        BigDecimal remainingAmount,
        LoanStatus status,
        String rejectionReason,
        LocalDateTime createdAt,
        LocalDateTime disbursedAt
) {
}
