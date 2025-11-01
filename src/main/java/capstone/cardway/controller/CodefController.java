package capstone.cardway.controller;

import capstone.cardway.domain.user.domain.User;
import capstone.cardway.domain.user.repository.UserRepository;
import capstone.cardway.external.codef.dto.request.CreateConnectedIdRequest;
import capstone.cardway.external.codef.dto.request.SyncTransactionRequest;
import capstone.cardway.global.exception.exceptions.BusinessException;
import capstone.cardway.global.response.BaseResponse;
import capstone.cardway.global.response.ResponseCode;
import capstone.cardway.external.codef.CodefService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/codef")
public class CodefController {
    private final CodefService codefService;
    private final UserRepository userRepository;


    // ConnectedID 생성
    @PostMapping("/connect")
    public ResponseEntity<BaseResponse<String>> connectCard(
            @AuthenticationPrincipal Integer userId,
            @RequestBody CreateConnectedIdRequest request
    ) {
        String connectedId = codefService.createOrAddConnectedId(userId, request);
        return ResponseEntity.ok(BaseResponse.onSuccess(ResponseCode.SUCCESS, connectedId));
    }

    // 보유 카드 동기화
    @PostMapping("/sync-cards")
    public ResponseEntity<BaseResponse<Void>> syncUserCards(
            @AuthenticationPrincipal Integer userId
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        if (user.getConnectedId() == null || user.getConnectedId().isEmpty()) {
            throw new BusinessException(ResponseCode.CODEF_CONNECTED_ID_NOT_FOUND);
        }

        // baseParams 생성
        HashMap<String, Object> baseParams = new HashMap<>();
        baseParams.put("id", user.getConnectedId());

        codefService.syncUserCards(userId, baseParams);

        return ResponseEntity.ok(BaseResponse.onSuccess(ResponseCode.SUCCESS, null));
    }

    // 카드 승인내역 동기화
    @PostMapping("/sync-transactions")
    public ResponseEntity<BaseResponse<Void>> syncCardTransactions(
            @AuthenticationPrincipal Integer userId,
            @RequestBody SyncTransactionRequest requestDto
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        if (user.getConnectedId() == null || user.getConnectedId().isEmpty()) {
            throw new BusinessException(ResponseCode.CODEF_CONNECTED_ID_NOT_FOUND);
        }

        HashMap<String, Object> baseParams = new HashMap<>();
        baseParams.put("id", user.getConnectedId());

        // 요청 연/월로 startDate, endDate 계산
        YearMonth requestedYM = YearMonth.of(requestDto.getYear(), requestDto.getMonth());
        LocalDate startDate = requestedYM.atDay(1);
        LocalDate endDate = requestedYM.equals(YearMonth.now())
                ? LocalDate.now()
                : requestedYM.atEndOfMonth();

        codefService.syncCardTransactions(userId, baseParams, startDate, endDate);

        return ResponseEntity.ok(BaseResponse.onSuccess(ResponseCode.SUCCESS, null));
    }
}