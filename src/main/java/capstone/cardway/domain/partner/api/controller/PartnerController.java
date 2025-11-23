package capstone.cardway.domain.partner.api.controller;

import capstone.cardway.domain.benefit.domain.dto.CardBenefitDto;
import capstone.cardway.domain.benefit.domain.dto.FinalCardBenefitDto;
import capstone.cardway.domain.benefit.service.BenefitService;
import capstone.cardway.domain.partner.api.dto.PartnerDto;
import capstone.cardway.domain.partner.api.dto.req.PartnerSearchRequest;
import capstone.cardway.domain.partner.api.dto.res.PartnerResponse;
import capstone.cardway.domain.partner.service.PartnerService;
import capstone.cardway.external.oauth.CustomOAuth2User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class PartnerController {
    private static final Logger log = LoggerFactory.getLogger(PartnerController.class);
    private final PartnerService partnerService;
    private final BenefitService benefitService;

    @GetMapping("/partners")
    public ResponseEntity<List<PartnerResponse>> getNearbyBenefitPartners(
            @AuthenticationPrincipal CustomOAuth2User principal,
            @RequestParam("x") Double x,
            @RequestParam("y") Double y
    ) {
        PartnerSearchRequest request = new PartnerSearchRequest(x, y);

        int userId = principal.getUser().getUserId();
        log.info("아이디: {}", userId);

        List<PartnerResponse> nearbyPartners = partnerService.findNearbyBenefitPartners(userId, request);

        return ResponseEntity.ok(nearbyPartners);
    }

    @GetMapping("/partners/{categoryCode}")
    public ResponseEntity<List<FinalCardBenefitDto>> getCardBenefitsByCategoryCode(
            @AuthenticationPrincipal CustomOAuth2User principal,
            @PathVariable String categoryCode) {

        int userIdInt = principal.getUser().getUserId();
        Long userId = (long) userIdInt;

        log.info("API 호출: 카테고리 혜택 조회. User ID: {}, Category Code: {}", userId, categoryCode);

        List<FinalCardBenefitDto> benefits = benefitService.getBenefitsForKakaoMapClick(
                userId,
                categoryCode
        );

        if (benefits.isEmpty()) {
            return ResponseEntity.ok(benefits);
        }

        return ResponseEntity.ok(benefits);
    }
}
