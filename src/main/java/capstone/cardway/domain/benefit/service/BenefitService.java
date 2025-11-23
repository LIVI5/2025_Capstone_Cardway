package capstone.cardway.domain.benefit.service;

import capstone.cardway.domain.benefit.domain.dto.CardBenefitDto;
import capstone.cardway.domain.benefit.repository.BenefitRepository;import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BenefitService {
    private final BenefitRepository benefitRepository;

    @Transactional(readOnly = true)
    public List<CardBenefitDto> getBenefitsForKakaoMapClick(Long userId, String kakaoCategoryCode) {

        List<CardBenefitDto> benefits = benefitRepository.findUserCardBenefitsByCategory(
                userId,
                kakaoCategoryCode
        );

        return benefits;
    }
}

