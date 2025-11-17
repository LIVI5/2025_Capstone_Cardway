package capstone.cardway.domain.user.repository;

import capstone.cardway.external.oauth.OAuthProvider;
import capstone.cardway.domain.user.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByOauthIdAndOauthProvider(String oauthId, OAuthProvider oauthProvider);
    Optional<User> findByUserId(int userId);
}