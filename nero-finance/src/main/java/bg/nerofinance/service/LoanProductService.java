package bg.nerofinance.service;

import bg.nerofinance.dto.LoanProductRequest;
import bg.nerofinance.dto.LoanProductResponse;
import bg.nerofinance.dto.QuoteResponse;
import bg.nerofinance.entity.LoanProduct;
import bg.nerofinance.entity.Promotion;
import bg.nerofinance.exception.BusinessException;
import bg.nerofinance.exception.NotFoundException;
import bg.nerofinance.mapper.LoanProductMapper;
import bg.nerofinance.repository.LoanProductRepository;
import bg.nerofinance.repository.PromotionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class LoanProductService {

    private final LoanProductRepository productRepository;
    private final PromotionRepository promotionRepository;
    private final LoanProductMapper productMapper;
    private final InstallmentCalculator calculator;

    public LoanProductService(LoanProductRepository productRepository,
                              PromotionRepository promotionRepository,
                              LoanProductMapper productMapper,
                              InstallmentCalculator calculator) {
        this.productRepository = productRepository;
        this.promotionRepository = promotionRepository;
        this.productMapper = productMapper;
        this.calculator = calculator;
    }

    @Transactional
    public LoanProductResponse create(LoanProductRequest request) {
        validateLimits(request);
        if (productRepository.existsByName(request.name().trim())) {
            throw new BusinessException("Вече има продукт с име " + request.name(), HttpStatus.CONFLICT);
        }
        LoanProduct saved = productRepository.save(productMapper.toEntity(request));
        return productMapper.toResponse(saved);
    }

    @Transactional
    public LoanProductResponse update(Long id, LoanProductRequest request) {
        validateLimits(request);
        LoanProduct product = getEntity(id);
        productMapper.updateEntity(product, request);
        return productMapper.toResponse(product);
    }

    /** Не трием продукти (има кредити по тях), а ги деактивираме. */
    @Transactional
    public void deactivate(Long id) {
        getEntity(id).setActive(false);
    }

    @Transactional(readOnly = true)
    public List<LoanProductResponse> getActive() {
        return productRepository.findByActiveTrueOrderByMinAmountAsc().stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LoanProductResponse getById(Long id) {
        return productMapper.toResponse(getEntity(id));
    }

    /** Кредитен калкулатор: каква ще е вноската, като се вземе предвид активната промоция. */
    @Transactional(readOnly = true)
    public QuoteResponse quote(Long productId, BigDecimal amount, int termMonths) {
        LoanProduct product = getEntity(productId);
        validateAmountAndTerm(product, amount, termMonths);

        Optional<Promotion> promotion = findBestPromotion(productId);
        BigDecimal rate = effectiveRate(product, promotion);
        BigDecimal monthly = calculator.monthlyPayment(amount, rate, termMonths);

        return new QuoteResponse(product.getId(), product.getName(), amount, termMonths, rate,
                promotion.map(Promotion::getName).orElse(null),
                monthly, calculator.totalToRepay(monthly, termMonths));
    }

    public Optional<Promotion> findBestPromotion(Long productId) {
        return promotionRepository.findActiveForProduct(productId, LocalDate.now()).stream().findFirst();
    }

    public BigDecimal effectiveRate(LoanProduct product, Optional<Promotion> promotion) {
        return promotion
                .map(p -> calculator.discountedRate(product.getAnnualInterestRate(), p.getDiscountPercent()))
                .orElse(product.getAnnualInterestRate());
    }

    public void validateAmountAndTerm(LoanProduct product, BigDecimal amount, int termMonths) {
        if (!product.isActive()) {
            throw new BusinessException("Продуктът \"" + product.getName() + "\" вече не се предлага");
        }
        if (amount.compareTo(product.getMinAmount()) < 0 || amount.compareTo(product.getMaxAmount()) > 0) {
            throw new BusinessException("Сумата трябва да е между " + product.getMinAmount()
                    + " и " + product.getMaxAmount() + " EUR");
        }
        if (termMonths < product.getMinTermMonths() || termMonths > product.getMaxTermMonths()) {
            throw new BusinessException("Срокът трябва да е между " + product.getMinTermMonths()
                    + " и " + product.getMaxTermMonths() + " месеца");
        }
    }

    public LoanProduct getEntity(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new NotFoundException("Продукт", id));
    }

    private void validateLimits(LoanProductRequest request) {
        if (request.minAmount().compareTo(request.maxAmount()) > 0) {
            throw new BusinessException("Минималната сума не може да е по-голяма от максималната");
        }
        if (request.minTermMonths() > request.maxTermMonths()) {
            throw new BusinessException("Минималният срок не може да е по-голям от максималния");
        }
    }
}
