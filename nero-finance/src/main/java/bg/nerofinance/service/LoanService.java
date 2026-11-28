package bg.nerofinance.service;

import bg.nerofinance.dto.*;
import bg.nerofinance.entity.*;
import bg.nerofinance.exception.BusinessException;
import bg.nerofinance.exception.InsufficientCashException;
import bg.nerofinance.exception.NotFoundException;
import bg.nerofinance.mapper.LoanMapper;
import bg.nerofinance.repository.LoanRepository;
import bg.nerofinance.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Основната бизнес логика: подаване, одобрение, изплащане и погасяване на кредити.
 */
@Service
public class LoanService {

    /** Статуси, при които клиентът "има кредит" и не може да подаде нова заявка. */
    static final Set<LoanStatus> ACTIVE_STATUSES =
            EnumSet.of(LoanStatus.SUBMITTED, LoanStatus.APPROVED, LoanStatus.DISBURSED, LoanStatus.OVERDUE);

    /** Месечната вноска може да е най-много 40% от месечния доход. */
    static final BigDecimal MAX_PAYMENT_TO_INCOME = new BigDecimal("0.40");

    private final LoanRepository loanRepository;
    private final PaymentRepository paymentRepository;
    private final ClientService clientService;
    private final LoanProductService productService;
    private final CashDeskService cashDeskService;
    private final InstallmentCalculator calculator;
    private final LoanMapper loanMapper;

    public LoanService(LoanRepository loanRepository,
                       PaymentRepository paymentRepository,
                       ClientService clientService,
                       LoanProductService productService,
                       CashDeskService cashDeskService,
                       InstallmentCalculator calculator,
                       LoanMapper loanMapper) {
        this.loanRepository = loanRepository;
        this.paymentRepository = paymentRepository;
        this.clientService = clientService;
        this.productService = productService;
        this.cashDeskService = cashDeskService;
        this.calculator = calculator;
        this.loanMapper = loanMapper;
    }

    // ------------------------------------------------------------------ 1. Подаване

    /** Заявка от служител за съществуващ клиент. */
    @Transactional
    public LoanResponse submit(LoanRequest request) {
        Client client = clientService.getEntity(request.clientId());
        return createLoan(client, request.productId(), request.amount(), request.termMonths());
    }

    /** Онлайн заявка от сайта: клиентът се създава (или обновява) и заявката се подава наведнъж. */
    @Transactional
    public LoanResponse submitOnline(OnlineApplicationRequest request) {
        Client client = clientService.findOrCreate(request.client());
        return createLoan(client, request.productId(), request.amount(), request.termMonths());
    }

    private LoanResponse createLoan(Client client, Long productId, BigDecimal amount, int termMonths) {
        LoanProduct product = productService.getEntity(productId);
        productService.validateAmountAndTerm(product, amount, termMonths);

        if (loanRepository.existsByClientIdAndStatusIn(client.getId(), ACTIVE_STATUSES)) {
            throw new BusinessException("Клиентът вече има активен кредит или чакаща заявка", HttpStatus.CONFLICT);
        }

        Optional<Promotion> promotion = productService.findBestPromotion(productId);
        BigDecimal rate = productService.effectiveRate(product, promotion);
        BigDecimal monthly = calculator.monthlyPayment(amount, rate, termMonths);

        Loan loan = new Loan();
        loan.setClient(client);
        loan.setProduct(product);
        loan.setPromotion(promotion.orElse(null));
        loan.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        loan.setTermMonths(termMonths);
        loan.setAnnualInterestRate(rate);
        loan.setMonthlyPayment(monthly);
        loan.setTotalToRepay(calculator.totalToRepay(monthly, termMonths));
        loan.setStatus(LoanStatus.SUBMITTED);

        return loanMapper.toResponse(loanRepository.save(loan));
    }

    // ------------------------------------------------------------------ 2. Одобрение / отказ

    /**
     * Автоматична проверка (скоринг): ако вноската е над 40% от дохода - отказ, иначе одобрение.
     */
    @Transactional
    public LoanResponse approve(Long loanId) {
        Loan loan = getEntity(loanId);
        requireStatus(loan, LoanStatus.SUBMITTED);

        BigDecimal income = loan.getClient().getMonthlyIncome();
        BigDecimal maxPayment = income.multiply(MAX_PAYMENT_TO_INCOME).setScale(2, RoundingMode.HALF_UP);

        loan.setDecidedAt(LocalDateTime.now());
        if (loan.getMonthlyPayment().compareTo(maxPayment) > 0) {
            loan.setStatus(LoanStatus.REJECTED);
            loan.setRejectionReason("Месечната вноска (" + loan.getMonthlyPayment()
                    + " EUR) надвишава 40% от дохода (" + maxPayment + " EUR)");
        } else {
            loan.setStatus(LoanStatus.APPROVED);
        }
        return loanMapper.toResponse(loan);
    }

    /** Ръчен отказ от служител. */
    @Transactional
    public LoanResponse reject(Long loanId, String reason) {
        Loan loan = getEntity(loanId);
        requireStatus(loan, LoanStatus.SUBMITTED, LoanStatus.APPROVED);
        loan.setStatus(LoanStatus.REJECTED);
        loan.setRejectionReason(reason);
        loan.setDecidedAt(LocalDateTime.now());
        return loanMapper.toResponse(loan);
    }

    // ------------------------------------------------------------------ 3. Изплащане (конкурентен достъп)

    /**
     * Изплаща одобрен кредит от касата и създава погасителния план.
     *
     * ВАЖНО: първо заключваме касата и чак след това четем кредита.
     * Ако двама служители натиснат "Изплати" едновременно, вторият чака първия.
     * Когато продължи, вижда новия баланс на касата и новия статус на кредита,
     * така че парите не могат да бъдат изплатени два пъти, а касата не може да отиде на минус.
     */
    @Transactional
    public LoanResponse disburse(Long loanId) {
        CashDesk desk = cashDeskService.lockMain();
        Loan loan = getEntity(loanId);
        requireStatus(loan, LoanStatus.APPROVED);

        if (desk.getBalance().compareTo(loan.getAmount()) < 0) {
            throw new InsufficientCashException(loan.getAmount(), desk.getBalance());
        }
        desk.setBalance(desk.getBalance().subtract(loan.getAmount()));

        loan.setStatus(LoanStatus.DISBURSED);
        loan.setDisbursedAt(LocalDateTime.now());

        LocalDate start = LocalDate.now();
        for (int i = 1; i <= loan.getTermMonths(); i++) {
            loan.addInstallment(new Installment(i, start.plusMonths(i), loan.getMonthlyPayment()));
        }
        return loanMapper.toResponse(loan);
    }

    // ------------------------------------------------------------------ 4. Плащане

    /** Клиентът внася пари. Те погасяват първо най-старата неплатена вноска. */
    @Transactional
    public LoanResponse pay(Long loanId, BigDecimal amount) {
        CashDesk desk = cashDeskService.lockMain();
        Loan loan = getEntity(loanId);
        requireStatus(loan, LoanStatus.DISBURSED, LoanStatus.OVERDUE);

        BigDecimal remaining = loan.getRemainingAmount();
        if (amount.compareTo(remaining) > 0) {
            throw new BusinessException("Сумата (" + amount + " EUR) надвишава остатъка по кредита ("
                    + remaining + " EUR)");
        }

        BigDecimal money = amount;
        for (Installment installment : loan.getInstallments()) {
            if (money.signum() == 0) {
                break;
            }
            if (!installment.isPaid()) {
                money = installment.pay(money);
            }
        }

        paymentRepository.save(new Payment(loan, amount));
        desk.setBalance(desk.getBalance().add(amount));
        updateStatusAfterPayment(loan, LocalDate.now());
        return loanMapper.toResponse(loan);
    }

    private void updateStatusAfterPayment(Loan loan, LocalDate today) {
        if (loan.getRemainingAmount().signum() == 0) {
            loan.setStatus(LoanStatus.REPAID);
        } else if (loan.getStatus() == LoanStatus.OVERDUE
                && loan.getInstallments().stream().noneMatch(i -> i.isOverdue(today))) {
            loan.setStatus(LoanStatus.DISBURSED);
        }
    }

    // ------------------------------------------------------------------ 5. Просрочие (вика се от scheduler-а)

    /** Маркира като OVERDUE всички кредити с неплатена вноска с минал падеж. Връща броя им. */
    @Transactional
    public int markOverdueLoans(LocalDate today) {
        List<Loan> loans = loanRepository.findLoansThatBecameOverdue(today);
        loans.forEach(loan -> loan.setStatus(LoanStatus.OVERDUE));
        return loans.size();
    }

    // ------------------------------------------------------------------ Четене

    @Transactional(readOnly = true)
    public LoanResponse getById(Long loanId) {
        return loanMapper.toResponse(getEntity(loanId));
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getByClient(Long clientId) {
        clientService.getEntity(clientId); // 404, ако клиентът не съществува
        return loanRepository.findByClientIdOrderByCreatedAtDesc(clientId).stream()
                .map(loanMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InstallmentResponse> getInstallments(Long loanId) {
        return getEntity(loanId).getInstallments().stream()
                .map(loanMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DisbursedReport disbursedReport(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new BusinessException("Крайната дата е преди началната");
        }
        BigDecimal total = loanRepository.sumDisbursedBetween(from.atStartOfDay(), to.plusDays(1).atStartOfDay());
        return new DisbursedReport(from, to, total == null ? BigDecimal.ZERO : total);
    }

    // ------------------------------------------------------------------ Помощни

    private Loan getEntity(Long loanId) {
        return loanRepository.findById(loanId).orElseThrow(() -> new NotFoundException("Кредит", loanId));
    }

    private void requireStatus(Loan loan, LoanStatus... allowed) {
        for (LoanStatus status : allowed) {
            if (loan.getStatus() == status) {
                return;
            }
        }
        throw new BusinessException("Операцията не е позволена за кредит в статус " + loan.getStatus(),
                HttpStatus.CONFLICT);
    }
}
