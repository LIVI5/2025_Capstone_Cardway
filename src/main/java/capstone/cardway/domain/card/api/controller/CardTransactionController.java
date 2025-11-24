package capstone.cardway.domain.card.api.controller;

import capstone.cardway.domain.card.domain.dto.CardTransactionRequest;
import capstone.cardway.domain.card.domain.dto.CardTransactionResponse;
import capstone.cardway.domain.card.service.CardTransactionService;
import capstone.cardway.external.oauth.CustomOAuth2User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cards/transactions")
@RequiredArgsConstructor
public class CardTransactionController {
    private final CardTransactionService cardTransactionService;

    @GetMapping
    public ResponseEntity<List<CardTransactionResponse>> getTransactions(
            @AuthenticationPrincipal CustomOAuth2User principal,
            @ModelAttribute CardTransactionRequest request) {

        // 인증된 사용자 ID 추출
        int userId = principal.getUser().getUserId();

        List<CardTransactionResponse> transactions = cardTransactionService.getTransactionsByDateRange(userId, request);

        return ResponseEntity.ok(transactions);
    }
}
