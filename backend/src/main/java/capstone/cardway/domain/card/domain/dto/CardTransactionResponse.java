package capstone.cardway.domain.card.domain.dto;

import capstone.cardway.domain.card.domain.entity.CardTransaction;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CardTransactionResponse {
    private Long transactionId;
    private String approvedAt;
    private String amount;
    private String storeName;
    private String storeType;

    public static CardTransactionResponse from (CardTransaction transaction) {
        return CardTransactionResponse.builder()
                .transactionId(transaction.getTransactionId())
                .approvedAt(transaction.getApprovedAt().toString())
                .amount(transaction.getAmount().toString())
                .storeName(transaction.getStoreName())
                .storeType(transaction.getStoreType())
                .build();
    }
}
