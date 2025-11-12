package capstone.cardway.external.codef.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class TransactionListResponse {
    @JsonProperty("data")
    private ResData data;

    @JsonProperty("result")
    private Result result;

    @Getter
    public static class ResData {
        @JsonProperty("resCardTranList")
        private List<TransactionInfo> transactionList;
    }

    @Getter
    public static class TransactionInfo {
        @JsonProperty("resDate")
        private String date; // 승인일자

        @JsonProperty("resTime")
        private String time; // 승인시각

        @JsonProperty("resMemberStoreName")
        private String storeName; // 가맹점명

        @JsonProperty("resUsedAmount")
        private String amount; // 승인금액

        @JsonProperty("resMemberStoreType")
        private String storeType; // 가맹점업종

        @JsonProperty("resCardNo")
        private String resCardNo; // 카드번호
    }

    @Getter
    public static class Result {
        @JsonProperty("code")
        private String code;
        @JsonProperty("message")
        private String message;
    }

    public boolean isSuccess() {
        return "CF-00000".equals(this.result.getCode());
    }
}
