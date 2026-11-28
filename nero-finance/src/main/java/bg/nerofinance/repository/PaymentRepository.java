package bg.nerofinance.repository;

import bg.nerofinance.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByLoanIdOrderByPaidAtAsc(Long loanId);
}
