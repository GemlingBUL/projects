package bg.nerofinance.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** Сума - използва се за плащане по кредит и за захранване на касата. */
public record AmountRequest(
        @NotNull(message = "Сумата е задължителна")
        @Positive(message = "Сумата трябва да е положителна")
        @Digits(integer = 10, fraction = 2, message = "Сумата може да има най-много 2 знака след запетаята")
        BigDecimal amount
) {
}
