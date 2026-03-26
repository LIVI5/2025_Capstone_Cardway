package capstone.cardway.domain.benefit.domain.dto;

import capstone.cardway.domain.card.domain.enums.CardCompany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CardBenefitDto {
    private String cardName;
    private long cardId;
    private CardCompany cardCompany;
    private String benefitComment;

}
