package bg.nerofinance.controller;

import bg.nerofinance.dto.ClientRequest;
import bg.nerofinance.dto.ClientResponse;
import bg.nerofinance.dto.LoanResponse;
import bg.nerofinance.service.ClientService;
import bg.nerofinance.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@Tag(name = "Клиенти")
public class ClientController {

    private final ClientService clientService;
    private final LoanService loanService;

    public ClientController(ClientService clientService, LoanService loanService) {
        this.clientService = clientService;
        this.loanService = loanService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Регистрира нов клиент")
    public ClientResponse create(@Valid @RequestBody ClientRequest request) {
        return clientService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновява данните на клиент")
    public ClientResponse update(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
        return clientService.update(id, request);
    }

    @GetMapping
    @Operation(summary = "Всички клиенти")
    public List<ClientResponse> getAll() {
        return clientService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Клиент по id")
    public ClientResponse getById(@PathVariable Long id) {
        return clientService.getById(id);
    }

    @GetMapping("/{id}/loans")
    @Operation(summary = "Всички кредити на клиент")
    public List<LoanResponse> getLoans(@PathVariable Long id) {
        return loanService.getByClient(id);
    }
}
