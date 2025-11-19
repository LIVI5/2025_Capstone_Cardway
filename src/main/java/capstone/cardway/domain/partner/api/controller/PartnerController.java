package capstone.cardway.domain.partner.api.controller;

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

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class PartnerController {
    private static final Logger log = LoggerFactory.getLogger(PartnerController.class);
    private final PartnerService partnerService;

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
}
