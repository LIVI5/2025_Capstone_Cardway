package capstone.cardway.domain.partner.api.controller;

import capstone.cardway.domain.partner.api.dto.PartnerDto;
import capstone.cardway.domain.partner.api.dto.req.PartnerSearchRequest;
import capstone.cardway.domain.partner.api.dto.res.PartnerResponse;
import capstone.cardway.domain.partner.domain.entity.Partner;
import capstone.cardway.domain.partner.service.PartnerService;
import com.sun.security.auth.UserPrincipal;
import lombok.RequiredArgsConstructor;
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

    @GetMapping("/partners/{userId}")
    public ResponseEntity<List<PartnerDto>> getPartnersForUserBenefits(@PathVariable int userId) {
        List<PartnerDto> partnerDtoList = partnerService.getPartnersForUserBenefits(userId);
        log.info("Retrieved {} partners for userId {}", partnerDtoList.size(), userId);
        return ResponseEntity.ok(partnerDtoList);
    }

    @GetMapping("/nearby-benefits/{userId}")
    public ResponseEntity<List<PartnerResponse>> getNearbyBenefitPartners(
            @PathVariable int userId,
            @RequestParam("x") Double x, // 2. 좌표 (Request Body 대신 Param으로 받는 예시)
            @RequestParam("y") Double y  // 2. 좌표
    ) {
        PartnerSearchRequest request = new PartnerSearchRequest(x, y); // (DTO 생성자가 있다는 가정)

        // 3. 새 서비스 메소드 호출
        List<PartnerResponse> nearbyPartners = partnerService.findNearbyBenefitPartners(userId, request);

        return ResponseEntity.ok(nearbyPartners);
    }
}
