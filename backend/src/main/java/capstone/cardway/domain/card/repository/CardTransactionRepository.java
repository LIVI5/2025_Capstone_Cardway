package capstone.cardway.domain.card.repository;

import capstone.cardway.domain.card.domain.dto.CardTransactionResponse;
import capstone.cardway.domain.card.domain.entity.CardTransaction;
import capstone.cardway.domain.user.domain.entity.UserCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {
    boolean existsByUserCardAndApprovedAtAndAmountAndStoreNameAndStoreType(
            UserCard userCard,
            LocalDateTime approvedAt,
            BigDecimal amount,
            String storeName,
            String storeType
    );
    @Query("SELECT ct FROM CardTransaction ct " +
            "JOIN ct.userCard uc " +
            "WHERE uc.user.userId = :userId " +
            "AND ct.approvedAt BETWEEN :startDate AND :endDate " +
            "ORDER BY ct.approvedAt DESC")
    List<CardTransaction> findTransactionsByUserIdAndDateRange(int userId, LocalDateTime startDate, LocalDateTime endDate);
}

