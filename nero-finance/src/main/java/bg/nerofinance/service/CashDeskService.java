package bg.nerofinance.service;

import bg.nerofinance.dto.CashDeskResponse;
import bg.nerofinance.entity.CashDesk;
import bg.nerofinance.repository.CashDeskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CashDeskService {
    private final CashDeskRepository cashDeskRepository;

    public CashDeskService(CashDeskRepository cashDeskRepository) {
        this.cashDeskRepository = cashDeskRepository;
    }

    @Transactional(readOnly = true)
    public CashDeskResponse getMain() {
        CashDesk desk = cashDeskRepository.findByName(CashDesk.MAIN)
                .orElseGet(() -> new CashDesk(CashDesk.MAIN, BigDecimal.ZERO));
        return new CashDeskResponse(desk.getName(), desk.getBalance());
    }

    @Transactional
    public CashDeskResponse deposit(BigDecimal amount) {
        CashDesk desk = lockMain();
        desk.setBalance(desk.getBalance().add(amount));
        return new CashDeskResponse(desk.getName(), desk.getBalance());
    }

    @Transactional
    public CashDesk lockMain() {
        return cashDeskRepository.findByNameForUpdate(CashDesk.MAIN)
                .orElseGet(() -> cashDeskRepository.save(new CashDesk(CashDesk.MAIN, BigDecimal.ZERO)));
    }
}
