package bg.nerofinance.repository;

import bg.nerofinance.entity.CashDesk;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CashDeskRepository extends JpaRepository<CashDesk, Long> {
    Optional<CashDesk> findByName(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CashDesk c where c.name = :name")
    Optional<CashDesk> findByNameForUpdate(@Param("name") String name);
}
