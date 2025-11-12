package capstone.cardway.external.codef.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class ConnectedIdResponse {

    @JsonProperty("data")
    private Data data;

    @Getter
    @NoArgsConstructor
    public static class Data {
        @JsonProperty("connectedId")
        private String connectedId;

        @JsonProperty("successList")
        private List<ResultInfo> successList;

        @JsonProperty("errorList")
        private List<ResultInfo> errorList;
    }

    @Getter
    @NoArgsConstructor
    public static class ResultInfo {
        @JsonProperty("code")
        private String code;

        @JsonProperty("message")
        private String message;

        @JsonProperty("clientType")
        private String clientType;

        @JsonProperty("loginType")
        private String loginType;

        @JsonProperty("countryCode")
        private String countryCode;

        @JsonProperty("organization")
        private String organization;

        @JsonProperty("businessType")
        private String businessType;
    }
}
