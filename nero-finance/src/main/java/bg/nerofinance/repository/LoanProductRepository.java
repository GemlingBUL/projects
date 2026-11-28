package bg.nerofinance.repository;

import bg.nerofinance.entity.LoanProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanProductRepository extends JpaRepository<LoanProduct, Long> {

    List<LoanProduct> findByActiveTrueOrderByMinAmountAsc();

    boolean existsByName(String name);
}
