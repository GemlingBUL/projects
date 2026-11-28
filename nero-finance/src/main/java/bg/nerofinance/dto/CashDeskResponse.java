package bg.nerofinance.dto;

import java.math.BigDecimal;

public record CashDeskResponse(String name, BigDecimal balance) {
}
