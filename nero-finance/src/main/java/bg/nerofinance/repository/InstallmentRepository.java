package bg.nerofinance.repository;

import bg.nerofinance.entity.Installment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstallmentRepository extends JpaRepository<Installment, Long> {

    List<Installment> findByLoanIdOrderByNumberAsc(Long loanId);
}
