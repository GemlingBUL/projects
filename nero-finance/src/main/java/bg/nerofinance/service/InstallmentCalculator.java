package bg.nerofinance.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Изчислява месечната вноска по анюитетната формула (равни вноски):
 *
 *   вноска = P * r * (1 + r)^n / ((1 + r)^n - 1)
 *
 * P = главница, r = месечна лихва (годишна / 12 / 100), n = брой месеци.
 */
@Component
public class InstallmentCalculator {

    private static final MathContext MC = MathContext.DECIMAL64;
    private static final BigDecimal TWELVE_HUNDRED = BigDecimal.valueOf(1200);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public BigDecimal monthlyPayment(BigDecimal principal, BigDecimal annualRatePercent, int months) {
        if (months < 1) {
            throw new IllegalArgumentException("Броят месеци трябва да е поне 1");
        }
        if (annualRatePercent.signum() == 0) {
            return principal.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
        }
        BigDecimal r = annualRatePercent.divide(TWELVE_HUNDRED, MC);
        BigDecimal growth = BigDecimal.ONE.add(r, MC).pow(months, MC);
        BigDecimal payment = principal.multiply(r, MC)
                .multiply(growth, MC)
                .divide(growth.subtract(BigDecimal.ONE, MC), MC);
        return payment.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal totalToRepay(BigDecimal monthlyPayment, int months) {
        return monthlyPayment.multiply(BigDecimal.valueOf(months)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Лихвата след промоция: напр. 24% с отстъпка 50% = 12%. */
    public BigDecimal discountedRate(BigDecimal annualRatePercent, BigDecimal discountPercent) {
        BigDecimal factor = HUNDRED.subtract(discountPercent).divide(HUNDRED, MC);
        return annualRatePercent.multiply(factor, MC).setScale(2, RoundingMode.HALF_UP);
    }
}
