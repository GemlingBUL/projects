package bg.nerofinance.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Касата на офиса. Кредит може да се изплати само ако в касата има достатъчно пари.
 * Тук е конкурентният достъп: двама служители не бива да изплатят повече пари, отколкото има.
 */
@Entity
@Table(name = "cash_desks")
public class CashDesk {

    public static final String MAIN = "MAIN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    public CashDesk() {
    }

    public CashDesk(String name, BigDecimal balance) {
        this.name = name;
        this.balance = balance;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
