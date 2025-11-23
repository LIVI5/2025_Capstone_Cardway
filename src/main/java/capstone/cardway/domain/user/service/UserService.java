package capstone.cardway.domain.user.service;

import capstone.cardway.domain.user.api.dto.res.UserProfileResponse;
import capstone.cardway.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(int userId) {
        return userRepository.findByUserId(userId)
                .map(UserProfileResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
    }
}
