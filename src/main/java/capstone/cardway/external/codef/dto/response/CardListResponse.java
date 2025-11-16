package capstone.cardway.external.codef.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CardListResponse {

    // CODEF 공통 응답 필드인 'data' 부분을 매핑하기 위한 외부 클래스
    @JsonProperty("data")
    private ResData data;

    // CODEF 공통 응답 필드
    @JsonProperty("result")
    private Result result;

    @Getter
    public static class ResData {
        // 실제 카드 목록 리스트
        @JsonProperty("resCardList")
        private List<CardInfo> cardList;
    }

    @Getter
    public static class CardInfo {
        @JsonProperty("resCardCo")
        private String company;

        @JsonProperty("resCardName")
        private String name;

        @JsonProperty("resCardNo")
        private String maskedCardNo;

        @JsonProperty("resValidPeriod")
        private String validPeriod;
    }

    @Getter
    public static class Result {
        @JsonProperty("code")
        private String code;

        @JsonProperty("message")
        private String message;
    }

    public boolean isSuccess() {
        // "CF-00000" 이면 성공
        return "CF-00000".equals(this.result.getCode());
    }
}