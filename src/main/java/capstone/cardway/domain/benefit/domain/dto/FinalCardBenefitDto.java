package capstone.cardway.domain.benefit.domain.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FinalCardBenefitDto {
    private String cardName;
    private String cardCompany;
    private String benefitComment;
}
