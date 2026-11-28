package bg.nerofinance.controller;

import bg.nerofinance.dto.PromotionRequest;
import bg.nerofinance.dto.PromotionResponse;
import bg.nerofinance.service.PromotionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promotions")
@Tag(name = "Промоции")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping
    @Operation(summary = "Промоции. active=true (по подразбиране) връща само валидните днес")
    public List<PromotionResponse> get(@RequestParam(defaultValue = "true") boolean active) {
        return active ? promotionService.getActive() : promotionService.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Създава промоция за един или няколко продукта")
    public PromotionResponse create(@Valid @RequestBody PromotionRequest request) {
        return promotionService.create(request);
    }
}
