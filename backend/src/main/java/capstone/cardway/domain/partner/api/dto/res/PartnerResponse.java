package capstone.cardway.domain.partner.api.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerResponse {

    private Long partnerId;
    private String partnerName;
    private String partnerImageUrl;
    private String categoryName;
    private Position position; // 위치 정보
    private String addressName;
    private String benefit;

    @Getter
    @Builder
    public static class Position {
        private String x;       // 경도
        private String y;       // 위도
        private int distance;   // 중심 좌표로부터의 거리 (단위: 미터)
    }

    /**
     * Kakao API Document를 Position 객체로 변환하는 정적 메소드
     */
    public static Position buildPosition(PartnerSearchResponse.Document document) {
        // Kakao API에서 distance는 String 타입으로 오므로 Integer로 파싱해야 합니다.
        String distStr = document.getDistance();
        int distance = (distStr != null && !distStr.isEmpty())
                ? Integer.parseInt(distStr)
                : 0; // null이거나 빈 문자열이면 0으로 기본값 설정

        return Position.builder()
                .x(document.getX())
                .y(document.getY())
                .distance(distance)
                .build();
    }
}