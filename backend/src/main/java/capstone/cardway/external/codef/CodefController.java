package capstone.cardway.external.codef;

import capstone.cardway.domain.user.domain.entity.User;
import capstone.cardway.domain.user.repository.UserRepository;
import capstone.cardway.external.codef.CodefService;
import capstone.cardway.external.codef.dto.request.CreateConnectedIdRequest;
import capstone.cardway.external.oauth.CustomOAuth2User;
import capstone.cardway.global.exception.exceptions.BusinessException;
import capstone.cardway.global.response.BaseResponse;
import capstone.cardway.global.response.ResponseCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/codef")
public class CodefController {

    private final CodefService codefService;
    private final UserRepository userRepository;

    // 카드사 연결 여부 확인
    @GetMapping("/check-connected")
    public ResponseEntity<BaseResponse<Boolean>> checkConnectedCard(
            @AuthenticationPrincipal CustomOAuth2User principal,
            @RequestParam String cardCompanyCode) {

        Integer userId = principal.getUser().getUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        boolean isConnected = user.getConnectedCompanyList().stream()
                .anyMatch(c -> c.getCode().equals(cardCompanyCode));

        return ResponseEntity.ok(BaseResponse.onSuccess(ResponseCode.SUCCESS, isConnected));
    }

    // 카드 연결 (ConnectedID 발급 또는 계정 추가)
    @PostMapping("/connect")
    public ResponseEntity<BaseResponse<String>> connectCard(
            @AuthenticationPrincipal CustomOAuth2User principal,
            @RequestBody CreateConnectedIdRequest request,
            @RequestParam String cardCompanyCode) {

        Integer userId = principal.getUser().getUserId();

        String connectedId = codefService.createConnectedAccount(userId, request, cardCompanyCode);
        return ResponseEntity.ok(BaseResponse.onSuccess(ResponseCode.SUCCESS, connectedId));
    }

    // 보유 카드 동기화
    @PostMapping("/sync-cards")
    public ResponseEntity<BaseResponse<Void>> syncUserCards(
            @AuthenticationPrincipal CustomOAuth2User principal,
            @RequestParam String cardCompanyCode) {

        Integer userId = principal.getUser().getUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        if (user.getConnectedId() == null || user.getConnectedId().isEmpty()) {
            throw new BusinessException(ResponseCode.CODEF_CONNECTED_ID_NOT_FOUND);
        }

        codefService.syncUserCards(userId, user.getConnectedId(), cardCompanyCode);
        return ResponseEntity.ok(BaseResponse.onSuccess(ResponseCode.SUCCESS, null));
    }

    // 카드 승인내역 동기화
    @PostMapping("/sync-transactions")
    public ResponseEntity<BaseResponse<Void>> syncCardTransactions(
            @AuthenticationPrincipal CustomOAuth2User principal,
            @RequestParam int year,
            @RequestParam int month
    ) {
        Integer userId = principal.getUser().getUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        if (user.getConnectedId() == null || user.getConnectedId().isEmpty()) {
            throw new BusinessException(ResponseCode.CODEF_CONNECTED_ID_NOT_FOUND);
        }

        YearMonth requestedYM = YearMonth.of(year, month);
        LocalDate startDate = requestedYM.atDay(1);
        LocalDate endDate = requestedYM.equals(YearMonth.now()) ? LocalDate.now() : requestedYM.atEndOfMonth();

        codefService.syncCardTransactions(userId, user.getConnectedId(), startDate, endDate);
        return ResponseEntity.ok(BaseResponse.onSuccess(ResponseCode.SUCCESS, null));
    }
}
