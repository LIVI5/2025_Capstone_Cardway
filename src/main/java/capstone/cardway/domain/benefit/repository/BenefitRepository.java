package capstone.cardway.domain.benefit.repository;

import capstone.cardway.domain.benefit.domain.entity.Benefit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BenefitRepository extends JpaRepository<Benefit, Long> {
    @Query("""
        SELECT b.category.categoryName 
        FROM Benefit b 
        WHERE b.card.cardId = :cardId
    """)
    List<String> findCategoryNamesByCardId(Long cardId);
}
