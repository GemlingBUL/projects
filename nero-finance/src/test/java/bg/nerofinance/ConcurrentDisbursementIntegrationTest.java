package bg.nerofinance;

import bg.nerofinance.dto.LoanRequest;
import bg.nerofinance.entity.CashDesk;
import bg.nerofinance.entity.Client;
import bg.nerofinance.entity.LoanProduct;
import bg.nerofinance.exception.InsufficientCashException;
import bg.nerofinance.repository.CashDeskRepository;
import bg.nerofinance.repository.ClientRepository;
import bg.nerofinance.repository.LoanProductRepository;
import bg.nerofinance.service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration тест за конкурентен достъп - аналогът на примера с "последния продукт":
 * два служителя натискат "Изплати" в един и същи момент.
 */
@SpringBootTest
@ActiveProfiles("test")
class ConcurrentDisbursementIntegrationTest {

    @Autowired LoanService loanService;
    @Autowired ClientRepository clientRepository;
    @Autowired LoanProductRepository productRepository;
    @Autowired CashDeskRepository cashDeskRepository;

    @Test
    void cashForOnlyOneLoan_twoSimultaneousDisbursements_onlyOneSucceeds() throws Exception {
        LoanProduct product = createProduct("Паралелен тест 1");
        Long loanA = approvedLoan(product, "0877000001");
        Long loanB = approvedLoan(product, "0877000002");
        setCash("1000"); // стига само за един кредит от 800

        Result result = runAtTheSameTime(List.of(loanA, loanB));

        assertThat(result.successes.get()).isEqualTo(1);
        assertThat(result.errors).hasSize(1);
        assertThat(result.errors.peek()).isInstanceOf(InsufficientCashException.class);
        assertThat(cashBalance()).isEqualByComparingTo("200"); // никога на минус
    }

    @Test
    void sameLoanDisbursedTwiceAtTheSameTime_moneyIsPaidOnlyOnce() throws Exception {
        LoanProduct product = createProduct("Паралелен тест 2");
        Long loan = approvedLoan(product, "0877000003");
        setCash("5000");

        Result result = runAtTheSameTime(List.of(loan, loan));

        assertThat(result.successes.get()).isEqualTo(1);
        assertThat(result.errors).hasSize(1);
        assertThat(cashBalance()).isEqualByComparingTo("4200"); // изплатени са само 800, не 1600
    }

    // ------------------------------------------------------------------ помощни

    private record Result(AtomicInteger successes, Queue<Throwable> errors) {
    }

    /** Пуска изплащанията в отделни нишки, които стартират точно в един и същи момент. */
    private Result runAtTheSameTime(List<Long> loanIds) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(loanIds.size());
        CountDownLatch startSignal = new CountDownLatch(1);
        Result result = new Result(new AtomicInteger(), new ConcurrentLinkedQueue<>());

        for (Long id : loanIds) {
            pool.submit(() -> {
                startSignal.await();
                try {
                    loanService.disburse(id);
                    result.successes.incrementAndGet();
                } catch (Exception e) {
                    result.errors.add(e);
                }
                return null;
            });
        }
        startSignal.countDown();
        pool.shutdown();
        assertThat(pool.awaitTermination(30, TimeUnit.SECONDS)).isTrue();
        return result;
    }

    private LoanProduct createProduct(String name) {
        return productRepository.save(new LoanProduct(name, null, new BigDecimal("100"),
                new BigDecimal("5000"), 1, 12, new BigDecimal("12")));
    }

    private Long approvedLoan(LoanProduct product, String phone) {
        Client client = clientRepository.save(new Client("Тест", "Клиент", phone, null, new BigDecimal("5000")));
        Long loanId = loanService.submit(new LoanRequest(client.getId(), product.getId(),
                new BigDecimal("800"), 6)).id();
        loanService.approve(loanId);
        return loanId;
    }

    private void setCash(String amount) {
        CashDesk desk = cashDeskRepository.findByName(CashDesk.MAIN)
                .orElseGet(() -> new CashDesk(CashDesk.MAIN, BigDecimal.ZERO));
        desk.setBalance(new BigDecimal(amount));
        cashDeskRepository.save(desk);
    }

    private BigDecimal cashBalance() {
        return cashDeskRepository.findByName(CashDesk.MAIN).orElseThrow().getBalance();
    }
}
