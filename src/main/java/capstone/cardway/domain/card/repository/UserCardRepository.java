package capstone.cardway.domain.card.repository;

import capstone.cardway.domain.card.domain.entity.Card;
import capstone.cardway.domain.user.domain.entity.User;
import capstone.cardway.domain.user.domain.entity.UserCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserCardRepository extends JpaRepository<UserCard, Long> {
    Optional<UserCard> findByUserAndCard(User user, Card card);
    List<UserCard> findAllByUser(User user);
    Optional<UserCard> findByUserAndIsMainTrue(User user);
}
