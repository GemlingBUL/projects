package bg.nerofinance.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** Онлайн заявка от сайта: данни за клиента + желан кредит в една стъпка. */
public record OnlineApplicationRequest(
        @NotNull @Valid
        ClientRequest client,

        @NotNull(message = "Продуктът е задължителен")
        Long productId,

        @NotNull @Positive(message = "Сумата трябва да е положителна")
        BigDecimal amount,

        @Min(value = 1, message = "Срокът е поне 1 месец")
        int termMonths
) {
}
