package bg.nerofinance.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InstallmentCalculatorTest {
    private final InstallmentCalculator calculator = new InstallmentCalculator();

    @Test
    void annuityPaymentMatchesKnownValue() {
        BigDecimal payment = calculator.monthlyPayment(new BigDecimal("1000"), new BigDecimal("12"), 12);
        assertThat(payment).isEqualByComparingTo("88.85");
    }

    @Test
    void zeroInterestSplitsAmountEqually() {
        BigDecimal payment = calculator.monthlyPayment(new BigDecimal("900"), BigDecimal.ZERO, 3);
        assertThat(payment).isEqualByComparingTo("300.00");
    }

    @Test
    void totalIsPaymentTimesMonths() {
        assertThat(calculator.totalToRepay(new BigDecimal("88.85"), 12)).isEqualByComparingTo("1066.20");
    }

    @Test
    void promotionDiscountReducesRate() {
        assertThat(calculator.discountedRate(new BigDecimal("24"), new BigDecimal("50")))
                .isEqualByComparingTo("12.00");
    }

    @Test
    void zeroMonthsIsNotAllowed() {
        assertThatThrownBy(() -> calculator.monthlyPayment(BigDecimal.TEN, BigDecimal.ONE, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
