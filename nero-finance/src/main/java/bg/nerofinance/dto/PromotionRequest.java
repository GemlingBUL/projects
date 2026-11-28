package bg.nerofinance.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record PromotionRequest(
        @NotBlank(message = "Името на промоцията е задължително")
        String name,

        @Size(max = 1000)
        String description,

        @NotNull
        @DecimalMin(value = "0.01", message = "Отстъпката трябва да е над 0%")
        @DecimalMax(value = "100.00", message = "Отстъпката не може да е над 100%")
        BigDecimal discountPercent,

        @NotNull LocalDate validFrom,

        @NotNull LocalDate validTo,

        @NotEmpty(message = "Промоцията трябва да важи за поне един продукт")
        Set<Long> productIds
) {
}
