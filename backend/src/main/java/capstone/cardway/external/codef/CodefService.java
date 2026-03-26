package capstone.cardway.external.codef;


import capstone.cardway.domain.card.domain.entity.CardTransaction;
import capstone.cardway.domain.card.domain.entity.Card;
import capstone.cardway.domain.card.domain.enums.CardCompany;
import capstone.cardway.domain.card.repository.CardRepository;
import capstone.cardway.domain.card.repository.CardTransactionRepository;
import capstone.cardway.domain.card.repository.UserCardRepository;
import capstone.cardway.domain.user.domain.entity.User;
import capstone.cardway.domain.user.domain.entity.UserCard;
import capstone.cardway.domain.user.repository.UserRepository;
import capstone.cardway.external.codef.dto.request.CreateConnectedIdRequest;
import capstone.cardway.external.codef.dto.response.CardListResponse;
import capstone.cardway.external.codef.dto.response.TransactionListResponse;
import capstone.cardway.external.codef.dto.response.ConnectedIdResponse;
import capstone.cardway.global.exception.exceptions.BusinessException;
import capstone.cardway.global.response.ResponseCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.codef.api.EasyCodef;
import io.codef.api.EasyCodefServiceType;
import io.codef.api.EasyCodefUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CodefService {

    private final EasyCodef easyCodef;
    private final EasyCodefUtil easyCodefUtil;
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;
    private final CardRepository cardRepository;
    private final UserCardRepository userCardRepository;
    private final CardTransactionRepository cardTransactionRepository;

    private static final String CREATE_CONNECTED_ID_PATH = "/v1/account/create";
    private static final String ADD_ACCOUNT_PATH = "/v1/account/add";
    private static final String CARD_LIST_PATH = "/v1/kr/card/p/account/card-list";
    private static final String TRANSACTION_LIST_PATH = "/v1/kr/card/p/account/approval-list";

    // connectedId 발급
    @Transactional
    public String createConnectedAccount(Integer userId, CreateConnectedIdRequest request, String cardCompanyCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        HashMap<String, Object> account = new HashMap<>();
        account.put("countryCode", "KR");
        account.put("businessType", "CD");
        account.put("organization", cardCompanyCode);
        account.put("clientType", "P");
        account.put("loginType", "1");
        account.put("id", request.getLoginId());

        try {
            log.info("codef 연결");
            account.put("password", easyCodefUtil.encryptRSA(request.getLoginPw(), easyCodef.getPublicKey()));
        } catch (Exception e) {
            log.error("Password encryption failed: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCode.CODEF_API_ERROR, "비밀번호 암호화 실패");
        }

        List<HashMap<String, Object>> accountList = List.of(account);
        HashMap<String, Object> params = new HashMap<>();
        params.put("accountList", accountList);

        boolean hasConnectedId = user.getConnectedId() != null && !user.getConnectedId().isEmpty();
        String apiPath = hasConnectedId ? ADD_ACCOUNT_PATH : CREATE_CONNECTED_ID_PATH;

        if (hasConnectedId) {
            params.put("connectedId", user.getConnectedId());
        }

        try {
            log.info("CODEF API request to {} with params: {}", apiPath, params);
            String response = easyCodef.requestProduct(apiPath, EasyCodefServiceType.DEMO, params);
            ConnectedIdResponse parsedResponse = objectMapper.readValue(response, ConnectedIdResponse.class);

            // 응답 코드 검증 추가
//            String resultCode = parsedResponse.getData().getErrorList().isEmpty() ?
//                    parsedResponse.getData().getSuccessList().get(0).getCode() :
//                    parsedResponse.getData().getErrorList().get(0).getCode();
//            if (!"CF-00000".equals(resultCode)) {
//                String message = parsedResponse.getData().getErrorList().isEmpty() ?
//                        parsedResponse.getData().getSuccessList().get(0).getMessage() :
//                        parsedResponse.getData().getErrorList().get(0).getMessage();
//                log.error("CODEF API failed - code: {}, message: {}", resultCode, message);
//                throw new BusinessException(ResponseCode.CODEF_API_ERROR,
//                        "카드사 로그인 실패: " + message);
//            }

            String connectedId = hasConnectedId ? user.getConnectedId() : parsedResponse.getData().getConnectedId();

            if (connectedId == null || connectedId.isEmpty()) {
                throw new BusinessException(ResponseCode.CODEF_API_ERROR, "connectedId not found in response");
            }

            // 성공한 경우에만 DB 업데이트
            if (!hasConnectedId) {
                user.updateConnectedId(connectedId);
            }

            user.addConnectedCompany(CardCompany.findByCode(cardCompanyCode));
            userRepository.save(user);

            return connectedId;
//        } catch (BusinessException e) {
//            throw e;
        } catch (Exception e) {
            log.error("CODEF API request failed: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCode.CODEF_API_ERROR, "CODEF 연결 실패");
        }
    }


    // 보유 카드 조회
    @Transactional
    public void syncUserCards(Integer userId, String connectedId, String cardCompanyCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        try {
            final AtomicBoolean hasMainCard = new AtomicBoolean(
                    userCardRepository.findByUserAndIsMainTrue(user).isPresent()
            );
            log.info("User {} currently has main card: {}", userId, hasMainCard);

            HashMap<String, Object> params = new HashMap<>();
            params.put("connectedId", connectedId);
            params.put("organization", cardCompanyCode);

            String jsonResponse = easyCodef.requestProduct(CARD_LIST_PATH, EasyCodefServiceType.DEMO, params);
            log.info("Card List Response: {}", jsonResponse);


            CardListResponse responseDto = objectMapper.readValue(jsonResponse, CardListResponse.class);
            log.info("Parsed Card List Response: {}", responseDto);

            if (!responseDto.isSuccess() || responseDto.getData() == null || responseDto.getData().isEmpty()) {
                log.warn("No card found or API call unsuccessful");
                return;
            }

            for (CardListResponse.ResData info : responseDto.getData()) {
                Card masterCard = cardRepository.findByCardName(info.getName()).orElse(null);
                if (masterCard == null) {
                    log.warn("Master card not found for name: {}", info.getName());
                    // 마스터 카드가 없으면 이 카드는 건너뛰고 다음 카드 처리
                    continue;
                }
                log.info("Master Card found: {}", masterCard.getCardName());

                userCardRepository.findByUserAndCard(user, masterCard)
                        .ifPresentOrElse(
                                existing -> log.info("이미 등록된 카드: {}", info.getName()),
                                () -> {
                                    String codefCardNo = info.getMaskedCardNo();

                                    // 카드번호가 4자리 미만인 경우 예외 방지
                                    if (codefCardNo == null || codefCardNo.length() < 4) {
                                        log.warn("Invalid or too short maskedCardNo for card {}: {}", info.getName(), codefCardNo);
                                        return; // 람다의 return (다음 카드로 넘어감)
                                    }

                                    String lastFour = codefCardNo.substring(codefCardNo.length() - 4);

                                    boolean isNewMain = false;

                                    if (!hasMainCard.get()) {
                                        // 메인 카드가 없었다면, 이 카드를 메인으로 설정하고 상태 업데이트
                                        isNewMain = true;

                                        hasMainCard.set(true);
                                        log.info("첫 메인 카드 설정됨: {}", info.getName());
                                    }

                                    UserCard newUserCard = UserCard.builder()
                                            .user(user)
                                            .card(masterCard)
                                            .codefCardNo(codefCardNo)
                                            .lastFourDigits(lastFour)
                                            .cardCompanyCode(cardCompanyCode)
                                            .isMain(isNewMain)
                                            .build();
                                    userCardRepository.save(newUserCard);
                                    log.info("새 카드 등록: {}", info.getName());
                                });
            }

        } catch (Exception e) {
            log.error("Failed to sync card: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCode.CODEF_API_ERROR, "보유 카드 동기화 실패");
        }
    }


    // 카드 승인내역 조회
    @Transactional
    public void syncCardTransactions(Integer userId, String connectedId, LocalDate startDate, LocalDate endDate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        // 연결된 카드사 목록 (User 엔티티에서 가져옴)
        List<CardCompany> connectedCompanies = user.getConnectedCompanyList();
        log.info("[SYNC] Connected Companies Count: {}", connectedCompanies.size());
        if (connectedCompanies.isEmpty()) return;

        // 사용자 카드 맵 (거래 내역 저장 시 사용)
        List<UserCard> userCards = user.getUserCards();
        Map<String, UserCard> cardMapByLast4 = userCards.stream()
                .filter(c -> c.getCodefCardNo() != null && c.getLastFourDigits() != null)
                .collect(Collectors.toMap(UserCard::getLastFourDigits, c -> c));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String start = startDate.format(formatter);
        String end = endDate.format(formatter);

        log.info("[SYNC] Date: {} ~ {}", start, end);

        // 연결된 각 카드사별로 거래 내역 조회
        for (CardCompany company : connectedCompanies) {
            log.info("[SYNC] Starting sync for company: {}", company);

            HashMap<String, Object> params = new HashMap<>();
            params.put("organization", company.getCode()); // 카드사 코드를 organization으로 사용
            params.put("connectedId", connectedId);
            params.put("startDate", start);
            params.put("endDate", end);
            params.put("orderBy", "0");
            params.put("inquiryType", "1"); // connectedId 사용 시 전체 조회
            params.put("memberStoreInfoType", "1");

            try {
                String response = easyCodef.requestProduct(TRANSACTION_LIST_PATH, EasyCodefServiceType.DEMO, params);
                log.info("[SYNC] response: {}", response);

                // DTO 변경사항 반영: responseDto.getData()가 List<TransactionInfo>를 반환함
                TransactionListResponse responseDto = objectMapper.readValue(response, TransactionListResponse.class);

                // Codef 응답 성공 확인 및 데이터 유효성 검사
                if (!responseDto.isSuccess() || responseDto.getData() == null) {
                    log.warn("[SYNC] API call failed for {}: Code={}, Message={}",
                            company,
                            responseDto.getResult().getCode(),
                            responseDto.getResult().getMessage());
                    continue;
                }

                processAndSaveTransactions(responseDto.getData(), cardMapByLast4);

                log.info("[SYNC-CARD-TRANSACTIONS] {} transactions processed for {}",
                        responseDto.getData().size(),
                        company);

            } catch (Exception e) {
                log.error("Failed to sync transactions for company {}", company, e);
            }
        }
    }

    private void processAndSaveTransactions(List<TransactionListResponse.TransactionInfo> transactions,
                                            Map<String, UserCard> cardMapByLast4) {
        log.info("[PROCESS] 거래 처리 시작: 총 {}건", transactions.size());

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        int savedCount = 0;
        int skippedCount = 0;

        for (TransactionListResponse.TransactionInfo info : transactions) {
            log.debug("[PROCESS] 거래 정보: resCardNo={}, date={}, time={}, amount={}, storeName={}",
                    info.getResCardNo(),
                    info.getDate(),
                    info.getTime(),
                    info.getAmount(),
                    info.getStoreName());

            String rawCodefCardNo = info.getResCardNo(); // 예: 511845******2328

            // ************** 수정된 부분: 뒷 4자리 추출 및 매칭 **************
            if (rawCodefCardNo == null || rawCodefCardNo.length() < 4) {
                log.warn("[PROCESS] Codef 응답 카드번호 형식 오류: {}", rawCodefCardNo);
                skippedCount++;
                continue;
            }

            String lastFourDigits = rawCodefCardNo.substring(rawCodefCardNo.length() - 4);

            UserCard parentCard = cardMapByLast4.get(lastFourDigits);

            if (parentCard == null) {
                log.warn("[PROCESS] 카드 매칭 실패: resCardNo={}, 등록된 카드번호 목록={}",
                        info.getResCardNo(),
                        cardMapByLast4.keySet());
                skippedCount++;
                continue;
            }

            try {
                LocalDateTime approvedAt = LocalDateTime.parse(info.getDate() + info.getTime(), dtf);
                BigDecimal amount = new BigDecimal(info.getAmount());

                boolean exists = cardTransactionRepository.existsByUserCardAndApprovedAtAndAmountAndStoreNameAndStoreType(
                        parentCard, approvedAt, amount, info.getStoreName(), info.getStoreType());

                if (exists) {
                    log.debug("[PROCESS] 이미 존재하는 거래: {}", info.getStoreName());
                    skippedCount++;
                } else {
                    CardTransaction transaction = CardTransaction.builder()
                            .userCard(parentCard)
                            .approvedAt(approvedAt)
                            .amount(amount)
                            .storeName(info.getStoreName())
                            .storeType(info.getStoreType())
                            .build();
                    cardTransactionRepository.save(transaction);
                    savedCount++;
                    log.debug("[PROCESS] 거래 저장 완료: storeName={}, amount={}", info.getStoreName(), amount);
                }
            } catch (Exception e) {
                log.error("[PROCESS] 거래 처리 중 오류: storeName={}, error={}",
                        info.getStoreName(),
                        e.getMessage(), e);
                skippedCount++;
            }
        }

        log.info("[PROCESS] 거래 처리 완료: 저장={}건, 스킵={}건", savedCount, skippedCount);
    }
}
