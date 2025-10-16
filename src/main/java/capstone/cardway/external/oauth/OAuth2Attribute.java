package capstone.cardway.external.oauth;

import capstone.cardway.domain.user.domain.OAuthProvider;
import capstone.cardway.domain.user.domain.User;
import lombok.Builder;
import lombok.Getter;
import java.util.Map;

@Getter
@Builder
public class OAuth2Attribute {
    private Map<String, Object> attributes; // 원본 데이터
    private OAuthProvider oauthProvider;
    private String oauthId;
    private String nickname;
    private String profileImageUrl;

    // Naver
    private static OAuth2Attribute ofNaver(Map<String, Object> attributes) {
        Map<String, Object> response = (Map<String, Object>) attributes.get("response");

        return OAuth2Attribute.builder()
                .oauthProvider(OAuthProvider.NAVER)
                .oauthId((String) response.get("id"))
                .nickname((String) response.get("nickname"))
                .profileImageUrl((String) response.get("profile_image"))
                .attributes(attributes) // 원본 데이터 저장
                .build();
    }

    // Kakao
    private static OAuth2Attribute ofKakao(Map<String, Object> attributes) {
        Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
        Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");

        return OAuth2Attribute.builder()
                .oauthProvider(OAuthProvider.KAKAO)
                .oauthId(String.valueOf(attributes.get("id"))) // ID는 최상위에 위치
                .nickname((String) profile.get("nickname"))
                .profileImageUrl((String) profile.get("profile_image_url"))
                .attributes(attributes) // 원본 데이터 저장
                .build();
    }

    // Provider에 따라 적절한 추출 메서드를 호출
    public static OAuth2Attribute of(String registrationId, Map<String, Object> attributes) {
        if ("naver".equalsIgnoreCase(registrationId)) {
            return ofNaver(attributes);
        }
        if ("kakao".equalsIgnoreCase(registrationId)) {
            return ofKakao(attributes);
        }
        // 지원하지 않는 Provider가 들어오면 예외 처리 필요
        throw new IllegalArgumentException("Unsupported OAuth Provider: " + registrationId);
    }

    // 추출한 속성을 User 엔티티로 변환 (가입 시 사용)
    public User toEntity() {
        // User 엔티티의 Builder를 사용하여 객체 생성
        return User.builder()
                .oauthId(this.oauthId)
                .oauthProvider(this.oauthProvider)
                .nickname(this.nickname)
                .profileImageUrl(this.profileImageUrl)
                .build();
    }
}
