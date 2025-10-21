package capstone.cardway.domain.card.domain;

import capstone.cardway.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Card extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "card_id")
    private Long cardId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardCompany cardCompany; // 카드사 (Enum 타입)

    @Column(nullable = false)
    private String cardName;

    @Column(nullable = false)
    private String cardImageUrl;

    // TODO: CardBenefit 클래스 생성 후 연결
//    @OneToMany(mappedBy = "card", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
//    private List<CardBenefit> benefits = new ArrayList<>();
}
