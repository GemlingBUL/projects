package bg.nerofinance.repository;

import bg.nerofinance.entity.Client;
import bg.nerofinance.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByPhone(String phone);

    boolean existsByPhone(String phone);

    /** Custom @Query: всички клиенти, които имат поне един кредит в даден статус (напр. OVERDUE). */
    @Query("select distinct l.client from Loan l where l.status = :status")
    List<Client> findClientsWithLoanStatus(@Param("status") LoanStatus status);
}
