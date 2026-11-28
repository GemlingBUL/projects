package bg.nerofinance.controller;

import bg.nerofinance.dto.LoanProductRequest;
import bg.nerofinance.dto.LoanProductResponse;
import bg.nerofinance.dto.QuoteResponse;
import bg.nerofinance.service.LoanProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Кредитни продукти")
public class LoanProductController {

    private final LoanProductService productService;

    public LoanProductController(LoanProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "Активните кредитни продукти")
    public List<LoanProductResponse> getActive() {
        return productService.getActive();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Продукт по id")
    public LoanProductResponse getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    @GetMapping("/{id}/quote")
    @Operation(summary = "Кредитен калкулатор: месечна вноска и обща сума (с промоция, ако има)")
    public QuoteResponse quote(@PathVariable Long id,
                               @RequestParam BigDecimal amount,
                               @RequestParam int termMonths) {
        return productService.quote(id, amount, termMonths);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Създава нов продукт")
    public LoanProductResponse create(@Valid @RequestBody LoanProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Променя продукт")
    public LoanProductResponse update(@PathVariable Long id, @Valid @RequestBody LoanProductRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Спира продукта (не го трие, защото може да има кредити по него)")
    public void deactivate(@PathVariable Long id) {
        productService.deactivate(id);
    }
}
