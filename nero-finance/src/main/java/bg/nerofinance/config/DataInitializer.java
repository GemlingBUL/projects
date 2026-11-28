package bg.nerofinance.config;

import bg.nerofinance.entity.CashDesk;
import bg.nerofinance.entity.Client;
import bg.nerofinance.entity.LoanProduct;
import bg.nerofinance.entity.Promotion;
import bg.nerofinance.repository.CashDeskRepository;
import bg.nerofinance.repository.ClientRepository;
import bg.nerofinance.repository.LoanProductRepository;
import bg.nerofinance.repository.PromotionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Примерни данни при стартиране, за да има какво да се види на сайта и в Swagger.
 * ВНИМАНИЕ: сумите и лихвите са примерни. Не се изпълнява при тестовете (профил "test").
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final LoanProductRepository productRepository;
    private final PromotionRepository promotionRepository;
    private final ClientRepository clientRepository;
    private final CashDeskRepository cashDeskRepository;

    public DataInitializer(LoanProductRepository productRepository, PromotionRepository promotionRepository,
                           ClientRepository clientRepository, CashDeskRepository cashDeskRepository) {
        this.productRepository = productRepository;
        this.promotionRepository = promotionRepository;
        this.clientRepository = clientRepository;
        this.cashDeskRepository = cashDeskRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        LoanProduct salary = productRepository.save(new LoanProduct(
                "Кредит до заплата",
                "Малка сума за няколко седмици до следващата заплата.",
                new BigDecimal("100"), new BigDecimal("800"), 1, 3, new BigDecimal("24.00")));

        LoanProduct installments = productRepository.save(new LoanProduct(
                "Кредит на вноски",
                "По-голяма сума с удобни месечни вноски.",
                new BigDecimal("300"), new BigDecimal("3000"), 3, 12, new BigDecimal("18.00")));

        LoanProduct big = productRepository.save(new LoanProduct(
                "Голям кредит",
                "За по-сериозни разходи - ремонт, обучение, техника.",
                new BigDecimal("1000"), new BigDecimal("5000"), 6, 24, new BigDecimal("15.00")));

        Promotion firstLoan = new Promotion(
                "Първи кредит с половин лихва",
                "За нови клиенти - 50% отстъпка от лихвата.",
                new BigDecimal("50"), LocalDate.now().minusDays(1), LocalDate.now().plusMonths(3));
        firstLoan.addProduct(salary);
        firstLoan.addProduct(installments);
        promotionRepository.save(firstLoan);

        Promotion winter = new Promotion(
                "Зимна промоция",
                "10% по-ниска лихва за големи кредити.",
                new BigDecimal("10"), LocalDate.now().minusDays(1), LocalDate.now().plusMonths(2));
        winter.addProduct(big);
        promotionRepository.save(winter);

        clientRepository.save(new Client("Иван", "Петров", "0888123456", "ivan@example.com",
                new BigDecimal("1500")));

        cashDeskRepository.save(new CashDesk(CashDesk.MAIN, new BigDecimal("20000")));
    }
}
