package bg.nerofinance.service;

import bg.nerofinance.dto.LoanResponse;
import bg.nerofinance.entity.*;
import bg.nerofinance.exception.BusinessException;
import bg.nerofinance.exception.InsufficientCashException;
import bg.nerofinance.mapper.LoanMapper;
import bg.nerofinance.repository.LoanRepository;
import bg.nerofinance.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/** Unit тестове на бизнес правилата с Mockito (без база данни). */
@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock LoanRepository loanRepository;
    @Mock PaymentRepository paymentRepository;
    @Mock ClientService clientService;
    @Mock LoanProductService productService;
    @Mock CashDeskService cashDeskService;
    @Spy InstallmentCalculator calculator = new InstallmentCalculator();
    @Spy LoanMapper loanMapper = new LoanMapper();

    @InjectMocks LoanService loanService;

    private Loan loan;

    @BeforeEach
    void setUp() {
        Client client = new Client("Мария", "Иванова", "0888000111", null, new BigDecimal("1000"));
        client.setId(1L);
        LoanProduct product = new LoanProduct("Тест", null, new BigDecimal("100"), new BigDecimal("5000"),
                1, 12, new BigDecimal("12"));
        product.setId(1L);

        loan = new Loan();
        loan.setId(10L);
        loan.setClient(client);
        loan.setProduct(product);
        loan.setAmount(new BigDecimal("1000"));
        loan.setTermMonths(3);
        loan.setAnnualInterestRate(new BigDecimal("12"));
        loan.setTotalToRepay(new BigDecimal("1020.06"));
        loan.setStatus(LoanStatus.SUBMITTED);
    }

    @Test
    void approveAcceptsWhenPaymentIsUnder40PercentOfIncome() {
        loan.setMonthlyPayment(new BigDecimal("340.02")); // 40% от 1000 = 400
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));

        LoanResponse result = loanService.approve(10L);

        assertThat(result.status()).isEqualTo(LoanStatus.APPROVED);
    }

    @Test
    void approveRejectsWhenPaymentIsOver40PercentOfIncome() {
        loan.setMonthlyPayment(new BigDecimal("400.01"));
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));

        LoanResponse result = loanService.approve(10L);

        assertThat(result.status()).isEqualTo(LoanStatus.REJECTED);
        assertThat(result.rejectionReason()).contains("40%");
    }

    @Test
    void cannotDisburseLoanThatIsNotApproved() {
        loan.setMonthlyPayment(new BigDecimal("340.02"));
        when(cashDeskService.lockMain()).thenReturn(new CashDesk(CashDesk.MAIN, new BigDecimal("5000")));
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan)); // статус SUBMITTED

        assertThatThrownBy(() -> loanService.disburse(10L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("SUBMITTED");
    }

    @Test
    void cannotDisburseWhenCashDeskHasNotEnoughMoney() {
        loan.setMonthlyPayment(new BigDecimal("340.02"));
        loan.setStatus(LoanStatus.APPROVED);
        CashDesk desk = new CashDesk(CashDesk.MAIN, new BigDecimal("999.99"));
        when(cashDeskService.lockMain()).thenReturn(desk);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.disburse(10L)).isInstanceOf(InsufficientCashException.class);
        assertThat(desk.getBalance()).isEqualByComparingTo("999.99"); // касата не е пипната
    }

    @Test
    void disburseTakesMoneyAndCreatesSchedule() {
        loan.setMonthlyPayment(new BigDecimal("340.02"));
        loan.setStatus(LoanStatus.APPROVED);
        CashDesk desk = new CashDesk(CashDesk.MAIN, new BigDecimal("5000"));
        when(cashDeskService.lockMain()).thenReturn(desk);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));

        LoanResponse result = loanService.disburse(10L);

        assertThat(result.status()).isEqualTo(LoanStatus.DISBURSED);
        assertThat(desk.getBalance()).isEqualByComparingTo("4000");
        assertThat(loan.getInstallments()).hasSize(3);
        assertThat(loan.getInstallments().get(0).getDueDate()).isEqualTo(LocalDate.now().plusMonths(1));
    }
}
