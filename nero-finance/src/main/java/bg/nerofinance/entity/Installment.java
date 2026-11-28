package bg.nerofinance.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Една вноска от погасителния план. */
@Entity
@Table(name = "installments")
public class Installment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Many-to-One: много вноски към един кредит. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id")
    private Loan loan;

    /** Пореден номер: 1, 2, 3 ... */
    @Column(nullable = false)
    private int number;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean paid = false;

    public Installment() {
    }

    public Installment(int number, LocalDate dueDate, BigDecimal amount) {
        this.number = number;
        this.dueDate = dueDate;
        this.amount = amount;
    }

    public BigDecimal getRemaining() {
        return amount.subtract(paidAmount);
    }

    /** Плаща част или цялата вноска. Връща колко пари са останали неизползвани. */
    public BigDecimal pay(BigDecimal money) {
        BigDecimal toPay = money.min(getRemaining());
        paidAmount = paidAmount.add(toPay);
        if (getRemaining().signum() == 0) {
            paid = true;
        }
        return money.subtract(toPay);
    }

    public boolean isOverdue(LocalDate today) {
        return !paid && dueDate.isBefore(today);
    }

    public Long getId() { return id; }
    public Loan getLoan() { return loan; }
    public void setLoan(Loan loan) { this.loan = loan; }
    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
}
