package bg.nerofinance.dto;

import java.math.BigDecimal;

public record ClientResponse(
        Long id,
        String firstName,
        String lastName,
        String phone,
        String email,
        BigDecimal monthlyIncome
) {
}
