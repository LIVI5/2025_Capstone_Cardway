package capstone.cardway.external.codef.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CardListResponse {

    @JsonProperty("data")
    private List<ResData> data;

    @JsonProperty("result")
    private Result result;

    public boolean isSuccess() {
        return "CF-00000".equals(this.result.getCode());
    }

    @Getter
    public static class ResData {
        // 단건 카드 객체
        @JsonProperty("resCardNo")
        private String maskedCardNo;

        @JsonProperty("resCardCo")
        private String company;

        @JsonProperty("resCardName")
        private String name;

        @JsonProperty("resValidPeriod")
        private String validPeriod;

        @JsonProperty("resIssueDate")
        private String issueDate;

        @JsonProperty("resCardType")
        private String cardType;

        @JsonProperty("resTrafficYN")
        private String trafficYN;

        @JsonProperty("resSleepYN")
        private String sleepYN;

        @JsonProperty("resState")
        private String state;

        @JsonProperty("resImageLink")
        private String imageLink;
    }

    @Getter
    public static class Result {
        @JsonProperty("code")
        private String code;

        @JsonProperty("message")
        private String message;
    }
}