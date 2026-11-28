package bg.nerofinance.repository;

import bg.nerofinance.entity.Loan;
import bg.nerofinance.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByClientIdOrderByCreatedAtDesc(Long clientId);

    boolean existsByClientIdAndStatusIn(Long clientId, Collection<LoanStatus> statuses);

    /** Custom @Query: колко пари са изплатени като кредити в даден период (за отчети). */
    @Query("select sum(l.amount) from Loan l where l.disbursedAt >= :from and l.disbursedAt < :to")
    BigDecimal sumDisbursedBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    /** Custom @Query: кредитите в статус DISBURSED, които имат неплатена вноска с минал падеж. */
    @Query("""
            select distinct l from Loan l join l.installments i
            where l.status = bg.nerofinance.entity.LoanStatus.DISBURSED
              and i.paid = false
              and i.dueDate < :today
            """)
    List<Loan> findLoansThatBecameOverdue(@Param("today") java.time.LocalDate today);
}
