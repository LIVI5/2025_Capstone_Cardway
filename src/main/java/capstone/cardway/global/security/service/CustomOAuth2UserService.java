package capstone.cardway.global.security.service;

import capstone.cardway.domain.user.domain.OAuthProvider;
import capstone.cardway.domain.user.domain.User;
import capstone.cardway.domain.user.repository.UserRepository;
import capstone.cardway.external.oauth.CustomOAuth2User;
import capstone.cardway.external.oauth.OAuth2Attribute;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId(); // Kakao, Naver
        OAuth2Attribute attributes = OAuth2Attribute.of(registrationId, oAuth2User.getAttributes());

        User user = findOrCreateUser(attributes);

        return new CustomOAuth2User(user, oAuth2User.getAttributes());
        }

    private User findOrCreateUser(OAuth2Attribute attributes) {
        return userRepository.findByOauthIdAndOauthProvider(
                attributes.getOauthId(),
                attributes.getOauthProvider()
        ).orElseGet(() -> {
            // DB에 정보가 없으면 attributes에서 User 엔티티 생성 후 저장
            User newUser = attributes.toEntity();
            return (User) userRepository.save(newUser);
        });
    }

}
