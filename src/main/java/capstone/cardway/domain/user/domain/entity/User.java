package capstone.cardway.domain.user.domain.entity;

import capstone.cardway.domain.card.domain.enums.CardCompany;
import capstone.cardway.external.oauth.OAuthProvider;
import capstone.cardway.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.*;
import java.util.stream.Collectors;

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

    @Column(name = "connected_company")
    private String connectedCompany; // CODEF에 연결된 카드사 목록 (콤마로 구분된 문자열)

    public List<CardCompany> getConnectedCompanyList() {
        if (connectedCompany == null || connectedCompany.isEmpty()) return new ArrayList<>();
        return Arrays.stream(connectedCompany.split(","))
                .map(code -> Arrays.stream(CardCompany.values())
                        .filter(c -> c.getCode().equals(code))
                        .findFirst().orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public void addConnectedCompany(CardCompany company) {
        Set<String> codes = (connectedCompany == null || connectedCompany.isEmpty())
                ? new HashSet<>()
                : new HashSet<>(Arrays.asList(connectedCompany.split(",")));

        if (!codes.contains(company.getCode())) {
            codes.add(company.getCode());
            connectedCompany = String.join(",", codes);
        }
    }

    public void updateConnectedId(String connectedId) {
        this.connectedId = connectedId;
    }

    // UserCard 1:N
    @Builder.Default
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserCard> userCards = new ArrayList<>();
}
