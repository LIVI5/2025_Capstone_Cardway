package capstone.cardway.domain.card.repository;

import capstone.cardway.domain.card.domain.entity.Card;
import capstone.cardway.domain.user.domain.entity.User;
import capstone.cardway.domain.user.domain.entity.UserCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserCardRepository extends JpaRepository<UserCard, Long> {
    Optional<UserCard> findByUserAndCard(User user, Card card);

    List<UserCard> findAllByUser(User user);

    List<UserCard> findByUser(User user);

    Optional<UserCard> findByUserAndIsMainTrue(User user);

    Optional<UserCard> findByUserCardIdAndUser_UserId(Long userCardId, Long userId);

    @Modifying
    @Query("UPDATE UserCard uc SET uc.isMain = false WHERE uc.user.userId = :userId AND uc.userCardId != :userCardId")
    void setAllOtherCardsToNotMain(@Param("userId") Long userId, @Param("userCardId") Long userCardId);
}
