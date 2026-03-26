package capstone.cardway.domain.partner.api.dto.res;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class PartnerSearchResponse {

    private List<Document> documents;

    @Getter
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class Document {
        private String addressName;
        private String categoryName;
        private String placeName;
        private String roadAddressName;
        private String placeUrl;
        private String x;
        private String y;
        private String distance;
    }
}