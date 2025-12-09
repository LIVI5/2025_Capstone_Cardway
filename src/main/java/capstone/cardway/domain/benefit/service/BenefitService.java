package capstone.cardway.domain.benefit.service;

import capstone.cardway.domain.benefit.domain.dto.CardBenefitDto;
import capstone.cardway.domain.benefit.domain.dto.FinalCardBenefitDto;
import capstone.cardway.domain.benefit.repository.BenefitRepository;
import capstone.cardway.domain.card.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BenefitService {
    private final BenefitRepository benefitRepository;
    private final CardRepository cardRepository;

    @Transactional(readOnly = true)
    public List<FinalCardBenefitDto> getBenefitsForKakaoMapClick(Long userId, String kakaoCategoryCode) {

        List<CardBenefitDto> rawBenefits = benefitRepository.findUserCardBenefitsByCategory(
                userId,
                kakaoCategoryCode
        );

        return rawBenefits.stream()
                .map(raw -> {
                    String benefitComment = raw.getBenefitComment();
                    String cleanedComment = benefitComment.replaceAll("\\(\\)", "");
                    String cardImage = cardRepository.findCardImageUrlByCardId(raw.getCardId());
                    System.out.println('c'+cardImage);
                    return FinalCardBenefitDto.builder()
                            .cardName(raw.getCardName())
                            .cardId(raw.getCardId())
                            .cardCompany(raw.getCardCompany().getDescription())
                            .benefitComment(cleanedComment)
                            .cardImage(cardImage)
                            .build();
                })
                .collect(Collectors.toList());
    }
}

