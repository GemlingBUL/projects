package bg.nerofinance;

import bg.nerofinance.entity.CashDesk;
import bg.nerofinance.repository.CashDeskRepository;
import bg.nerofinance.service.LoanService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration тест на бизнес сценарий: пуска цялото приложение (с истинска H2 база)
 * и минава през HTTP заявки целия живот на един кредит.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoanFlowIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired CashDeskRepository cashDeskRepository;
    @Autowired LoanService loanService;

    @Test
    void fullLoanLifecycle_applyApproveDisbursePayRepaid() throws Exception {
        setCash("10000");
        long productId = createProduct("Продукт за сценарий");

        // 1. Онлайн заявка от сайта
        String application = """
                {"client": {"firstName": "Георги", "lastName": "Димитров", "phone": "0877111222",
                            "email": "georgi@example.com", "monthlyIncome": 2000},
                 "productId": %d, "amount": 1200, "termMonths": 3}
                """.formatted(productId);
        String created = post("/api/loans/online-application", application)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andReturn().getResponse().getContentAsString();
        long loanId = ((Number) JsonPath.read(created, "$.id")).longValue();

        // 2. Втора заявка от същия клиент не е позволена, докато първата е активна
        post("/api/loans/online-application", application)
                .andExpect(status().isConflict());

        // 3. Одобрение (вноска ~408 EUR < 40% от 2000 EUR)
        post("/api/loans/" + loanId + "/approve", "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // 4. Изплащане от касата
        String disbursed = post("/api/loans/" + loanId + "/disburse", "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISBURSED"))
                .andReturn().getResponse().getContentAsString();
        BigDecimal total = decimal(disbursed, "$.totalToRepay");
        BigDecimal monthly = decimal(disbursed, "$.monthlyPayment");
        assertThat(cashBalance()).isEqualByComparingTo("8800");

        mvc.perform(get("/api/loans/" + loanId + "/installments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // 5. Повторно изплащане на същия кредит -> 409
        post("/api/loans/" + loanId + "/disburse", "").andExpect(status().isConflict());

        // 6. Плащане на повече от остатъка -> 400
        post("/api/loans/" + loanId + "/payments", "{\"amount\": " + total.add(BigDecimal.ONE) + "}")
                .andExpect(status().isBadRequest());

        // 7. Първа вноска
        post("/api/loans/" + loanId + "/payments", "{\"amount\": " + monthly + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISBURSED"));

        // 8. Остатъкът наведнъж -> кредитът е погасен
        BigDecimal rest = total.subtract(monthly);
        post("/api/loans/" + loanId + "/payments", "{\"amount\": " + rest + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REPAID"))
                .andExpect(jsonPath("$.remainingAmount").value(0));

        assertThat(cashBalance()).isEqualByComparingTo(new BigDecimal("8800").add(total));
    }

    @Test
    void unpaidInstallmentMakesLoanOverdue_andClientAppearsInReport() throws Exception {
        setCash("10000");
        long productId = createProduct("Продукт за просрочие");
        String application = """
                {"client": {"firstName": "Петя", "lastName": "Колева", "phone": "0899555666",
                            "monthlyIncome": 3000},
                 "productId": %d, "amount": 500, "termMonths": 2}
                """.formatted(productId);
        String created = post("/api/loans/online-application", application)
                .andReturn().getResponse().getContentAsString();
        long loanId = ((Number) JsonPath.read(created, "$.id")).longValue();
        post("/api/loans/" + loanId + "/approve", "");
        post("/api/loans/" + loanId + "/disburse", "");

        // Симулираме, че scheduler-ът се изпълнява след 40 дни
        int marked = loanService.markOverdueLoans(LocalDate.now().plusDays(40));
        assertThat(marked).isGreaterThanOrEqualTo(1);

        mvc.perform(get("/api/loans/" + loanId))
                .andExpect(jsonPath("$.status").value("OVERDUE"));
        mvc.perform(get("/api/office/reports/overdue-clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.phone == '0899555666')]").exists());
    }

    @Test
    void invalidClientReturns400WithFieldErrors() throws Exception {
        post("/api/clients", """
                {"firstName": "", "lastName": "Тест", "phone": "12345", "monthlyIncome": -10}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.phone").value("Невалиден български мобилен номер"))
                .andExpect(jsonPath("$.fieldErrors.monthlyIncome").exists());
    }

    @Test
    void amountOutsideProductLimitsIsRejected() throws Exception {
        long productId = createProduct("Продукт за лимити");
        mvc.perform(get("/api/products/" + productId + "/quote")
                        .param("amount", "99999").param("termMonths", "3"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Сумата трябва да е между")));
    }

    @Test
    void unknownLoanReturns404() throws Exception {
        mvc.perform(get("/api/loans/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Кредит с id 999999 не е намерен"));
    }

    // ------------------------------------------------------------------ помощни

    private ResultActions post(String url, String json) throws Exception {
        return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private long createProduct(String name) throws Exception {
        String json = """
                {"name": "%s", "description": "тест", "minAmount": 100, "maxAmount": 5000,
                 "minTermMonths": 1, "maxTermMonths": 12, "annualInterestRate": 12}
                """.formatted(name);
        String body = post("/api/products", json)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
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

    private static BigDecimal decimal(String json, String path) {
        Object value = JsonPath.read(json, path);
        return new BigDecimal(value.toString());
    }
}
