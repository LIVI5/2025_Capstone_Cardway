package capstone.cardway.domain.card.api.controller;

import capstone.cardway.domain.card.service.UserCardService;
import capstone.cardway.external.oauth.CustomOAuth2User;
import capstone.cardway.global.exception.exceptions.BusinessException;
import capstone.cardway.global.response.ResponseCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class UserCardController {
    private final UserCardService userCardService;

    @PatchMapping("/cards/main/{userCardId}")
    public ResponseEntity<Void> setMainCard(
            @AuthenticationPrincipal CustomOAuth2User principal,
            @PathVariable Long userCardId
    ) {
        try {
            int userId = principal.getUser().getUserId();
            userCardService.setMainCard((long) userId, userCardId);

            return ResponseEntity.ok().build();

        } catch (Exception e) {
            log.error("Failed to set main card for user {} with card {}: {}",
                    principal.getUser().getUserId(), userCardId, e.getMessage(), e);

            throw new BusinessException(ResponseCode.FAIL_TO_SET_MAIN_CARD, "Failed to set main card");
        }
    }
}
