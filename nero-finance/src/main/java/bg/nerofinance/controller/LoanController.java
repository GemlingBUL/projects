package bg.nerofinance.controller;

import bg.nerofinance.dto.*;
import bg.nerofinance.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Кредити")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Подава заявка за кредит от регистриран клиент")
    public LoanResponse submit(@Valid @RequestBody LoanRequest request) {
        return loanService.submit(request);
    }

    @PostMapping("/online-application")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Онлайн заявка от сайта (клиент + кредит в една стъпка)")
    public LoanResponse submitOnline(@Valid @RequestBody OnlineApplicationRequest request) {
        return loanService.submitOnline(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Кредит по id")
    public LoanResponse getById(@PathVariable Long id) {
        return loanService.getById(id);
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Автоматична проверка: одобрява или отказва според дохода")
    public LoanResponse approve(@PathVariable Long id) {
        return loanService.approve(id);
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Ръчен отказ с причина")
    public LoanResponse reject(@PathVariable Long id, @Valid @RequestBody RejectRequest request) {
        return loanService.reject(id, request.reason());
    }

    @PostMapping("/{id}/disburse")
    @Operation(summary = "Изплаща одобрен кредит от касата и създава погасителен план")
    public LoanResponse disburse(@PathVariable Long id) {
        return loanService.disburse(id);
    }

    @PostMapping("/{id}/payments")
    @Operation(summary = "Плащане по кредит")
    public LoanResponse pay(@PathVariable Long id, @Valid @RequestBody AmountRequest request) {
        return loanService.pay(id, request.amount());
    }

    @GetMapping("/{id}/installments")
    @Operation(summary = "Погасителен план")
    public List<InstallmentResponse> installments(@PathVariable Long id) {
        return loanService.getInstallments(id);
    }
}
