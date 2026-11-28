package bg.nerofinance.repository;

import bg.nerofinance.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    /**
     * Custom @Query: активните днес промоции за даден продукт, най-изгодната е първа.
     * Използва се автоматично при подаване на заявка за кредит.
     */
    @Query("""
            select pr from Promotion pr join pr.products p
            where p.id = :productId
              and :today between pr.validFrom and pr.validTo
            order by pr.discountPercent desc
            """)
    List<Promotion> findActiveForProduct(@Param("productId") Long productId, @Param("today") LocalDate today);

    @Query("select pr from Promotion pr where :today between pr.validFrom and pr.validTo order by pr.validTo")
    List<Promotion> findActive(@Param("today") LocalDate today);
}
