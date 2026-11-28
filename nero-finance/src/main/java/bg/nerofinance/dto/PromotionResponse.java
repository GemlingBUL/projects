package bg.nerofinance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PromotionResponse(
        Long id,
        String name,
        String description,
        BigDecimal discountPercent,
        LocalDate validFrom,
        LocalDate validTo,
        List<String> productNames
) {
}
