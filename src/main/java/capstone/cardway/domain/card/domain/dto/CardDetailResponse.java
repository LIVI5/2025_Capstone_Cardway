package capstone.cardway.domain.card.domain.dto;

import capstone.cardway.domain.benefit.domain.entity.Benefit;
import capstone.cardway.domain.partner.domain.entity.Partner;
import capstone.cardway.domain.card.domain.entity.Card;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class CardDetailResponse {

    private String cardName;
    private String cardImageUrl;
    private String cardCompany;
    private List<BenefitInfo> benefits;

    @Getter
    @Builder
    public static class BenefitInfo {
        private String categoryName;
        private String benefitTitle;  // 새로 추가된 필드
        private String benefitComment;
        private List<String> partnerNames;

        public static BenefitInfo from(Benefit benefit) {
            return BenefitInfo.builder()
                    .categoryName(benefit.getCategory() != null ?
                            benefit.getCategory().getCategoryName() : null)
                    .benefitTitle(benefit.getBenefitTitle())  // 새로 추가
                    .benefitComment(benefit.getBenefitComment())
                    .partnerNames(
                            benefit.getCategory() != null ?
                                    benefit.getCategory().getPartners().stream()
                                            .map(Partner::getPartnerName)
                                            .collect(Collectors.toList())
                                    : List.of()  // category가 null일 경우 빈 리스트
                    )
                    .build();
        }
    }

    public static CardDetailResponse fromCard(Card card) {
        return CardDetailResponse.builder()
                .cardName(card.getCardName())
                .cardImageUrl(card.getCardImageUrl())
                .cardCompany(card.getCardCompany().getDescription())
                .benefits(
                        card.getBenefits().stream()
                                .map(BenefitInfo::from)
                                .collect(Collectors.toList())
                )
                .build();
    }
}