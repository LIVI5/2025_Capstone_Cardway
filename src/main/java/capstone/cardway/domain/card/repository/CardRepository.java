package capstone.cardway.domain.card.repository;



import capstone.cardway.domain.card.domain.entity.Card;
import capstone.cardway.domain.card.domain.enums.CardCompany;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    // 현재 DB에 등록된 카드인지 조회
    Optional<Card> findByCardCompanyAndCardName(CardCompany cardCompany, String name);

    Optional<Card> findByCardName(String name);
}
