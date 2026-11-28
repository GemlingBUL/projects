package bg.nerofinance.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ClientRequest(
        @NotBlank(message = "Името е задължително")
        @Size(max = 100)
        String firstName,

        @NotBlank(message = "Фамилията е задължителна")
        @Size(max = 100)
        String lastName,

        @NotBlank(message = "Телефонът е задължителен")
        @Pattern(regexp = "^(\\+359|0)8[789]\\d{7}$", message = "Невалиден български мобилен номер")
        String phone,

        @Email(message = "Невалиден имейл")
        String email,

        @NotNull(message = "Месечният доход е задължителен")
        @Positive(message = "Месечният доход трябва да е положително число")
        BigDecimal monthlyIncome
) {
}
