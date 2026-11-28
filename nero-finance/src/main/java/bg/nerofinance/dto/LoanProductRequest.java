package bg.nerofinance.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record LoanProductRequest(
        @NotBlank(message = "Името на продукта е задължително")
        String name,

        @Size(max = 1000)
        String description,

        @NotNull @Positive
        BigDecimal minAmount,

        @NotNull @Positive
        BigDecimal maxAmount,

        @Min(value = 1, message = "Срокът е поне 1 месец")
        int minTermMonths,

        @Min(value = 1, message = "Срокът е поне 1 месец")
        @Max(value = 120, message = "Срокът е най-много 120 месеца")
        int maxTermMonths,

        @NotNull
        @DecimalMin(value = "0.00", message = "Лихвата не може да е отрицателна")
        @DecimalMax(value = "100.00", message = "Лихвата не може да е над 100%")
        BigDecimal annualInterestRate
) {
}
