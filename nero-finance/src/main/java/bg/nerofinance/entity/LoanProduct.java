package bg.nerofinance.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/** Кредитен продукт, напр. "Кредит до заплата". */
@Entity
@Table(name = "loan_products")
public class LoanProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal minAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal maxAmount;

    @Column(nullable = false)
    private int minTermMonths;

    @Column(nullable = false)
    private int maxTermMonths;

    /** Годишен лихвен процент, напр. 18.00 означава 18%. */
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal annualInterestRate;

    @Column(nullable = false)
    private boolean active = true;

    /** Many-to-Many: един продукт може да участва в много промоции. */
    @ManyToMany(mappedBy = "products")
    private Set<Promotion> promotions = new HashSet<>();

    public LoanProduct() {
    }

    public LoanProduct(String name, String description, BigDecimal minAmount, BigDecimal maxAmount,
                       int minTermMonths, int maxTermMonths, BigDecimal annualInterestRate) {
        this.name = name;
        this.description = description;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.minTermMonths = minTermMonths;
        this.maxTermMonths = maxTermMonths;
        this.annualInterestRate = annualInterestRate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getMinAmount() { return minAmount; }
    public void setMinAmount(BigDecimal minAmount) { this.minAmount = minAmount; }
    public BigDecimal getMaxAmount() { return maxAmount; }
    public void setMaxAmount(BigDecimal maxAmount) { this.maxAmount = maxAmount; }
    public int getMinTermMonths() { return minTermMonths; }
    public void setMinTermMonths(int minTermMonths) { this.minTermMonths = minTermMonths; }
    public int getMaxTermMonths() { return maxTermMonths; }
    public void setMaxTermMonths(int maxTermMonths) { this.maxTermMonths = maxTermMonths; }
    public BigDecimal getAnnualInterestRate() { return annualInterestRate; }
    public void setAnnualInterestRate(BigDecimal annualInterestRate) { this.annualInterestRate = annualInterestRate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Set<Promotion> getPromotions() { return promotions; }
    public void setPromotions(Set<Promotion> promotions) { this.promotions = promotions; }
}
