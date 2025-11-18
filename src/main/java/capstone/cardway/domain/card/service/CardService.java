package capstone.cardway.domain.card.service;

import capstone.cardway.domain.card.domain.dto.CardDetailResponse;
import capstone.cardway.domain.card.domain.dto.MyCardResponse;
import capstone.cardway.domain.card.domain.entity.Card;
import capstone.cardway.domain.card.repository.CardRepository;
import capstone.cardway.domain.card.repository.UserCardRepository;
import capstone.cardway.domain.user.domain.entity.User;
import capstone.cardway.domain.user.domain.entity.UserCard;
import capstone.cardway.domain.user.repository.UserRepository;
import capstone.cardway.global.exception.exceptions.BusinessException;
import capstone.cardway.global.response.ResponseCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CardService {
    private final UserRepository userRepository;
    private final UserCardRepository userCardRepository;
    private final CardRepository cardRepository;

    public List<MyCardResponse> getMyCards(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        List<UserCard> userCards = userCardRepository.findByUser(user);

        return userCards.stream()
                .map(MyCardResponse::from)
                .collect(Collectors.toList());
    }

    public CardDetailResponse getCardDetail(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new BusinessException(ResponseCode.CARD_NOT_FOUND));

        return CardDetailResponse.fromCard(card);
    }
}