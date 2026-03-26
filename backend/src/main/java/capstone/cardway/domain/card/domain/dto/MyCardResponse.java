package capstone.cardway.domain.card.domain.dto;

import capstone.cardway.domain.card.domain.entity.Card;
import capstone.cardway.domain.user.domain.entity.UserCard;
import capstone.cardway.domain.benefit.domain.entity.Benefit;
import capstone.cardway.domain.partner.domain.entity.Partner;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MyCardResponse {

    private String cardName;
    private String company;
    private String lastFourDigits;
    private List<String> partners;
    private boolean isMain;
    private String cardImageUrl;

    private Long cardId;
    private Long userCardId;

    public static MyCardResponse from(UserCard userCard) {

        Card card = userCard.getCard();

        List<String> partnerNames = card.getBenefits()
                .stream()
                .map(Benefit::getCategory)  // getCategoryId() → getCategory()
                .filter(category -> category != null)  // null 체크 추가
                .distinct()
                .flatMap(category ->
                        category.getPartners()
                                .stream()
                                .map(Partner::getPartnerName)
                )
                .distinct()
                .collect(Collectors.toList());

        return new MyCardResponse(
                card.getCardName(),
                card.getCardCompany().getDescription(),
                userCard.getLastFourDigits(),
                partnerNames,
                userCard.isMain(),
                card.getCardImageUrl(),
                card.getCardId(),
                userCard.getUserCardId()
        );
    }
}