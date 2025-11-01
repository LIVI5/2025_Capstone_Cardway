package capstone.cardway.domain.user.domain;

import capstone.cardway.external.oauth.OAuthProvider;
import capstone.cardway.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class User extends BaseEntity {
    @Id // PK
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(nullable = false, unique = true)
    private String oauthId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OAuthProvider oauthProvider; //KAKAO, NAVER

    @Column(nullable = false, length = 50)
    private String nickname; // 사용자 이름

    @Column(length = 500)
    private String profileImageUrl; // 사용자의 프로필 사진 URL

    @Column(length = 100)
    private String connectedId; // CODEF Connected ID (NULL 허용)

    public void updateConnectedId(String connectedId) {
        this.connectedId = connectedId;
    }

    // UserCard 1:N
    @Builder.Default
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserCard> userCards = new ArrayList<>();
}
