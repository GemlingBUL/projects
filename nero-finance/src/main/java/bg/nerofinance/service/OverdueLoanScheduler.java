package bg.nerofinance.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Фонова задача: всяка нощ проверява за просрочени кредити. */
@Component
public class OverdueLoanScheduler {

    private static final Logger log = LoggerFactory.getLogger(OverdueLoanScheduler.class);

    private final LoanService loanService;

    public OverdueLoanScheduler(LoanService loanService) {
        this.loanService = loanService;
    }

    @Scheduled(cron = "${nero.overdue-cron}")
    public void markOverdueLoans() {
        int count = loanService.markOverdueLoans(LocalDate.now());
        log.info("Проверка за просрочия: {} нови просрочени кредита", count);
    }
}
