package bg.nerofinance.mapper;

import bg.nerofinance.dto.LoanProductRequest;
import bg.nerofinance.dto.LoanProductResponse;
import bg.nerofinance.entity.LoanProduct;
import org.springframework.stereotype.Component;

@Component
public class LoanProductMapper {

    public LoanProduct toEntity(LoanProductRequest request) {
        LoanProduct product = new LoanProduct();
        updateEntity(product, request);
        return product;
    }

    public void updateEntity(LoanProduct product, LoanProductRequest request) {
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setMinAmount(request.minAmount());
        product.setMaxAmount(request.maxAmount());
        product.setMinTermMonths(request.minTermMonths());
        product.setMaxTermMonths(request.maxTermMonths());
        product.setAnnualInterestRate(request.annualInterestRate());
    }

    public LoanProductResponse toResponse(LoanProduct product) {
        return new LoanProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getMinAmount(),
                product.getMaxAmount(),
                product.getMinTermMonths(),
                product.getMaxTermMonths(),
                product.getAnnualInterestRate(),
                product.isActive());
    }
}
