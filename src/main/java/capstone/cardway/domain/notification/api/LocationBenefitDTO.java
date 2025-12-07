package capstone.cardway.domain.notification.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class LocationBenefitDTO {

// 위치 기반 혜택 조회 요청
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private Double latitude;
        private Double longitude;
    }

// 위치 기반 혜택 조회 응답 DTO
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Boolean hasAvailableBenefits;
        private BenefitMatchInfo benefit;  // 첫 번째로 매칭된 혜택 1개만
    }

// 혜택 상세정보 DTO
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BenefitMatchInfo {
        private String partnerName;        // 가맹점명
        private Double distance;           // 거리 (미터)
        private String cardName;           // 카드명
        private String cardImageUrl;       // 카드 이미지
        private String benefitTitle;       // 혜택 제목
        private String benefitComment;     // 혜택 설명
        private String categoryName;       // 카테고리명
        private Boolean isMainCard;        // 메인 카드 여부
    }

}
