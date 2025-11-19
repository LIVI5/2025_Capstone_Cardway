package capstone.cardway.domain.card.repository;

import capstone.cardway.domain.card.domain.entity.CardTransaction;
import capstone.cardway.domain.user.domain.entity.UserCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {
    boolean existsByUserCardAndApprovedAtAndAmountAndStoreNameAndStoreType(
            UserCard userCard,
            LocalDateTime approvedAt,
            BigDecimal amount,
            String storeName,
            String storeType
    );
}
