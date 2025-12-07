package capstone.cardway.domain.card.api.controller;

import capstone.cardway.domain.card.domain.dto.CardDetailResponse;
import capstone.cardway.domain.card.domain.dto.MyCardResponse;
import capstone.cardway.domain.card.service.CardService;
import capstone.cardway.external.oauth.CustomOAuth2User;
import capstone.cardway.global.response.BaseResponse;
import capstone.cardway.global.response.ResponseCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @GetMapping("/my")
    public ResponseEntity<BaseResponse<List<MyCardResponse>>> getMyCards(
            @AuthenticationPrincipal CustomOAuth2User principal
    ) {
        Integer userId = principal.getUser().getUserId();

        List<MyCardResponse> cards = cardService.getMyCards(userId);

        return ResponseEntity.ok(
                BaseResponse.onSuccess(ResponseCode.SUCCESS, cards)
        );
    }
    @GetMapping("/{cardId}")
    public ResponseEntity<BaseResponse<CardDetailResponse>> getCardDetail(
            @PathVariable Long cardId) {
        CardDetailResponse response = cardService.getCardDetail(cardId);
        return ResponseEntity.ok(BaseResponse.onSuccess(ResponseCode.SUCCESS, response));
    }
}
