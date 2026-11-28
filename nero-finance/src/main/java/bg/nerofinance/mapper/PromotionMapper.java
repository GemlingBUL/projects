package bg.nerofinance.mapper;

import bg.nerofinance.dto.PromotionResponse;
import bg.nerofinance.entity.LoanProduct;
import bg.nerofinance.entity.Promotion;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PromotionMapper {

    public PromotionResponse toResponse(Promotion promotion) {
        List<String> productNames = promotion.getProducts().stream()
                .map(LoanProduct::getName)
                .sorted()
                .toList();
        return new PromotionResponse(
                promotion.getId(),
                promotion.getName(),
                promotion.getDescription(),
                promotion.getDiscountPercent(),
                promotion.getValidFrom(),
                promotion.getValidTo(),
                productNames);
    }
}
