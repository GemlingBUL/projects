package bg.nerofinance.service;

import bg.nerofinance.dto.ClientRequest;
import bg.nerofinance.dto.ClientResponse;
import bg.nerofinance.entity.Client;
import bg.nerofinance.entity.LoanStatus;
import bg.nerofinance.exception.BusinessException;
import bg.nerofinance.exception.NotFoundException;
import bg.nerofinance.mapper.ClientMapper;
import bg.nerofinance.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public ClientService(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    @Transactional
    public ClientResponse create(ClientRequest request) {
        String phone = ClientMapper.normalizePhone(request.phone());
        if (clientRepository.existsByPhone(phone)) {
            throw new BusinessException("Вече има клиент с телефон " + phone, HttpStatus.CONFLICT);
        }
        Client saved = clientRepository.save(clientMapper.toEntity(request));
        return clientMapper.toResponse(saved);
    }

    @Transactional
    public ClientResponse update(Long id, ClientRequest request) {
        Client client = getEntity(id);
        String phone = ClientMapper.normalizePhone(request.phone());
        clientRepository.findByPhone(phone)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new BusinessException("Вече има клиент с телефон " + phone, HttpStatus.CONFLICT);
                });
        clientMapper.updateEntity(client, request);
        return clientMapper.toResponse(client);
    }

    /** Използва се при онлайн заявка: ако клиентът съществува (по телефон) - обновяваме данните му. */
    @Transactional
    public Client findOrCreate(ClientRequest request) {
        String phone = ClientMapper.normalizePhone(request.phone());
        return clientRepository.findByPhone(phone)
                .map(existing -> {
                    clientMapper.updateEntity(existing, request);
                    return existing;
                })
                .orElseGet(() -> clientRepository.save(clientMapper.toEntity(request)));
    }

    @Transactional(readOnly = true)
    public ClientResponse getById(Long id) {
        return clientMapper.toResponse(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> getAll() {
        return clientRepository.findAll().stream().map(clientMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> getClientsWithOverdueLoans() {
        return clientRepository.findClientsWithLoanStatus(LoanStatus.OVERDUE).stream()
                .map(clientMapper::toResponse)
                .toList();
    }

    public Client getEntity(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new NotFoundException("Клиент", id));
    }
}
