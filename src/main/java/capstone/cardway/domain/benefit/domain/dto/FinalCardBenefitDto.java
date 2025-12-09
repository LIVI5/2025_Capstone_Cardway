package capstone.cardway.domain.benefit.domain.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FinalCardBenefitDto {
    private String cardName;
    private long cardId;
    private String cardCompany;
    private String benefitComment;
    private String cardImage;
}
