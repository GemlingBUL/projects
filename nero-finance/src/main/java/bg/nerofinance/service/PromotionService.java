package bg.nerofinance.service;

import bg.nerofinance.dto.PromotionRequest;
import bg.nerofinance.dto.PromotionResponse;
import bg.nerofinance.entity.LoanProduct;
import bg.nerofinance.entity.Promotion;
import bg.nerofinance.exception.BusinessException;
import bg.nerofinance.exception.NotFoundException;
import bg.nerofinance.mapper.PromotionMapper;
import bg.nerofinance.repository.LoanProductRepository;
import bg.nerofinance.repository.PromotionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final LoanProductRepository productRepository;
    private final PromotionMapper promotionMapper;

    public PromotionService(PromotionRepository promotionRepository,
                            LoanProductRepository productRepository,
                            PromotionMapper promotionMapper) {
        this.promotionRepository = promotionRepository;
        this.productRepository = productRepository;
        this.promotionMapper = promotionMapper;
    }

    @Transactional
    public PromotionResponse create(PromotionRequest request) {
        if (request.validTo().isBefore(request.validFrom())) {
            throw new BusinessException("Крайната дата на промоцията е преди началната");
        }
        Promotion promotion = new Promotion(request.name().trim(), request.description(),
                request.discountPercent(), request.validFrom(), request.validTo());

        for (Long productId : request.productIds()) {
            LoanProduct product = productRepository.findById(productId)
                    .orElseThrow(() -> new NotFoundException("Продукт", productId));
            promotion.addProduct(product);
        }
        return promotionMapper.toResponse(promotionRepository.save(promotion));
    }

    @Transactional(readOnly = true)
    public List<PromotionResponse> getActive() {
        return promotionRepository.findActive(LocalDate.now()).stream()
                .map(promotionMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PromotionResponse> getAll() {
        return promotionRepository.findAll().stream().map(promotionMapper::toResponse).toList();
    }
}
