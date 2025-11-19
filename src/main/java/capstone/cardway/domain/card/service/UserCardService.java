package capstone.cardway.domain.card.service;

import capstone.cardway.domain.card.repository.UserCardRepository;
import capstone.cardway.domain.user.domain.entity.UserCard;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserCardService {
    private final UserCardRepository userCardRepository;

    @Transactional
    public UserCard setMainCard(Long userId, Long userCardId) {
        UserCard mainCard = userCardRepository.findByUserCardIdAndUser_UserId(userCardId, userId)
                .orElseThrow(() -> new IllegalArgumentException("UserCard not found or does not belong to the user."));

        mainCard.setMain(true);
        userCardRepository.save(mainCard);

        userCardRepository.setAllOtherCardsToNotMain(userId, userCardId);

        return mainCard;
    }
}
