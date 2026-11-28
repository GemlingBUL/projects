package bg.nerofinance.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** Заявка за кредит от вече регистриран клиент (използва се от служителите). */
public record LoanRequest(
        @NotNull(message = "Клиентът е задължителен")
        Long clientId,

        @NotNull(message = "Продуктът е задължителен")
        Long productId,

        @NotNull @Positive(message = "Сумата трябва да е положителна")
        BigDecimal amount,

        @Min(value = 1, message = "Срокът е поне 1 месец")
        int termMonths
) {
}
