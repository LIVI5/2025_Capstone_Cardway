package capstone.cardway.external.codef;


import capstone.cardway.domain.card.domain.CardTransaction;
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
    private static final String TRANSACTION_LIST_PATH = "/v1/kr/card/p/approval/approval-list";

    // 카드사 연결 및 connectedId 발급
    @Transactional
    public String createOrAddConnectedId(Integer userId, CreateConnectedIdRequest request, String cardCompanyCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        // 카드사 중복 체크
        List<String> connectedCompanies = user.getConnectedCompany() == null ? new ArrayList<>() :
                new ArrayList<>(Arrays.asList(user.getConnectedCompany().split(",")));

        if (connectedCompanies.contains(cardCompanyCode)) {
            log.info("User {} already connected to company {}", userId, cardCompanyCode);
            return user.getConnectedId();
        }

        // CODEF 요청용 account 생성
        HashMap<String, Object> account = new HashMap<>();
        account.put("organization", cardCompanyCode);
        account.put("id", request.getLoginId());
        try {
            account.put("password", easyCodefUtil.encryptRSA(request.getLoginPw(), easyCodef.getPublicKey()));
        } catch (Exception e) {
            log.error("RSA encryption failed for user {}: {}", userId, e.getMessage());
            throw new BusinessException(ResponseCode.CODEF_API_ERROR, "비밀번호 암호화 실패");
        }

        List<HashMap<String, Object>> accountList = new ArrayList<>();
        accountList.add(account);

        HashMap<String, Object> params = new HashMap<>();
        params.put("accountList", accountList);
        params.put("grantType", "password");

        boolean hasConnectedId = user.getConnectedId() != null && !user.getConnectedId().isEmpty();
        String apiPath = hasConnectedId ? ADD_ACCOUNT_PATH : CREATE_CONNECTED_ID_PATH;

        if (hasConnectedId) {
            params.put("connectedId", user.getConnectedId());
        }

        try {
            String response = easyCodef.requestProduct(apiPath, EasyCodefServiceType.DEMO, params);
            ConnectedIdResponse responseDto = objectMapper.readValue(response, ConnectedIdResponse.class);

            String connectedId = hasConnectedId ? user.getConnectedId() : responseDto.getData().getConnectedId();

            if (connectedId == null || connectedId.isEmpty()) {
                throw new BusinessException(ResponseCode.CODEF_API_ERROR, "connectedId not found in response");
            }

            // connectedId와 카드사 추가
            if (!hasConnectedId) {
                user.setConnectedId(connectedId);
                log.info("CODEF connectedId created for user {}: {}", userId, connectedId);
            }

            if (!connectedCompanies.contains(cardCompanyCode)) {
                connectedCompanies.add(cardCompanyCode);
                user.setConnectedCompany(String.join(",", connectedCompanies));
            }

            userRepository.save(user);

            return connectedId;

        } catch (Exception e) {
            log.error("CODEF API request failed for user {}: {}", userId, e.getMessage(), e);
            throw new BusinessException(ResponseCode.CODEF_API_ERROR, "CODEF 연결 실패");
        }
    }

    // 보유 카드 조회
    @Transactional
    public void syncUserCards(Integer userId, String connectedId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        try {
            HashMap<String, Object> params = new HashMap<>();
            params.put("id", connectedId);

            String jsonResponse = easyCodef.requestProduct(CARD_LIST_PATH, EasyCodefServiceType.DEMO, params);
            CardListResponse responseDto = objectMapper.readValue(jsonResponse, CardListResponse.class);

            if (!responseDto.isSuccess() || responseDto.getData().getCardList() == null) return;

            for (CardListResponse.CardInfo info : responseDto.getData().getCardList()) {
                CardCompany companyEnum = CardCompany.findByDescription(info.getCompany());
                if (companyEnum == null) continue;

                Card masterCard = cardRepository.findByCardCompanyAndCardName(companyEnum, info.getName()).orElse(null);
                if (masterCard == null) continue;

                userCardRepository.findByUserAndCard(user, masterCard)
                        .ifPresentOrElse(
                                existing -> log.info("이미 등록된 카드: {}", info.getName()),
                                () -> {
                                    String codefCardNo = info.getMaskedCardNo();
                                    String lastFour = codefCardNo.substring(codefCardNo.length() - 4);
                                    UserCard newUserCard = UserCard.builder()
                                            .user(user)
                                            .card(masterCard)
                                            .codefCardNo(codefCardNo)
                                            .lastFourDigits(lastFour)
                                            .build();
                                    userCardRepository.save(newUserCard);
                                    log.info("새 카드 등록: {}", info.getName());
                                });
            }
        } catch (Exception e) {
            log.error("Failed to sync cards: {}", e.getMessage(), e);
            throw new BusinessException(ResponseCode.CODEF_API_ERROR, "보유 카드 동기화 실패");
        }
    }

    // 카드 승인내역 조회
    @Transactional
    public void syncCardTransactions(Integer userId, String connectedId, LocalDate startDate, LocalDate endDate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        List<UserCard> userCards = user.getUserCards();
        if (userCards.isEmpty()) return;

        Map<String, UserCard> cardMap = userCards.stream()
                .filter(c -> c.getCodefCardNo() != null)
                .collect(Collectors.toMap(UserCard::getCodefCardNo, c -> c));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String start = startDate.format(formatter);
        String end = endDate.format(formatter);

        for (UserCard userCard : userCards) {
            HashMap<String, Object> params = new HashMap<>();
            params.put("organization", userCard.getCard().getCardCompany().getCode());
            params.put("cardNo", userCard.getCodefCardNo());
            params.put("startDate", start);
            params.put("endDate", end);
            params.put("orderBy", "0");
            params.put("inquiryType", "1");
            params.put("memberStoreInfoType", "1");

            try {
                String response = easyCodef.requestProduct(TRANSACTION_LIST_PATH, EasyCodefServiceType.DEMO, params);
                TransactionListResponse responseDto = objectMapper.readValue(response, TransactionListResponse.class);

                if (!responseDto.isSuccess() || responseDto.getData().getTransactionList() == null) continue;

                processAndSaveTransactions(responseDto.getData().getTransactionList(), cardMap);
            } catch (Exception e) {
                log.error("Failed to sync transactions for card {}: {}", userCard.getCard().getCardName(), e.getMessage());
            }
        }
    }

    private void processAndSaveTransactions(List<TransactionListResponse.TransactionInfo> transactions,
                                            Map<String, UserCard> cardMap) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

        for (TransactionListResponse.TransactionInfo info : transactions) {
            UserCard parentCard = cardMap.get(info.getResCardNo());
            if (parentCard == null) continue;

            LocalDateTime approvedAt = LocalDateTime.parse(info.getDate() + info.getTime(), dtf);
            BigDecimal amount = new BigDecimal(info.getAmount());

            boolean exists = cardTransactionRepository.existsByUserCardAndApprovedAtAndAmountAndStoreNameAndStoreType(
                    parentCard, approvedAt, amount, info.getStoreName(), info.getStoreType());

            if (!exists) {
                CardTransaction transaction = CardTransaction.builder()
                        .userCard(parentCard)
                        .approvedAt(approvedAt)
                        .amount(amount)
                        .storeName(info.getStoreName())
                        .storeType(info.getStoreType())
                        .build();
                cardTransactionRepository.save(transaction);
            }
        }
    }
}
