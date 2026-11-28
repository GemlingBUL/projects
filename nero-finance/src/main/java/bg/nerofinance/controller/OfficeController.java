package bg.nerofinance.controller;

import bg.nerofinance.dto.AmountRequest;
import bg.nerofinance.dto.CashDeskResponse;
import bg.nerofinance.dto.ClientResponse;
import bg.nerofinance.dto.DisbursedReport;
import bg.nerofinance.service.CashDeskService;
import bg.nerofinance.service.ClientService;
import bg.nerofinance.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Каса и отчети за офиса. */
@RestController
@RequestMapping("/api/office")
@Tag(name = "Офис: каса и отчети")
public class OfficeController {

    private final CashDeskService cashDeskService;
    private final ClientService clientService;
    private final LoanService loanService;

    public OfficeController(CashDeskService cashDeskService, ClientService clientService, LoanService loanService) {
        this.cashDeskService = cashDeskService;
        this.clientService = clientService;
        this.loanService = loanService;
    }

    @GetMapping("/cash-desk")
    @Operation(summary = "Наличност в касата")
    public CashDeskResponse cashDesk() {
        return cashDeskService.getMain();
    }

    @PostMapping("/cash-desk/deposit")
    @Operation(summary = "Захранване на касата")
    public CashDeskResponse deposit(@Valid @RequestBody AmountRequest request) {
        return cashDeskService.deposit(request.amount());
    }

    @GetMapping("/reports/overdue-clients")
    @Operation(summary = "Клиенти с просрочени кредити")
    public List<ClientResponse> overdueClients() {
        return clientService.getClientsWithOverdueLoans();
    }

    @GetMapping("/reports/disbursed")
    @Operation(summary = "Общо изплатени кредити за период (дати във формат 2026-12-31)")
    public DisbursedReport disbursed(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return loanService.disbursedReport(from, to);
    }
}
