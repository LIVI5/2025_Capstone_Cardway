package capstone.cardway.domain.card.domain.entity;

import capstone.cardway.domain.benefit.domain.entity.Benefit;
import capstone.cardway.domain.card.domain.enums.CardCompany;
import capstone.cardway.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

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

    @OneToMany(mappedBy = "card", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Benefit> benefits = new ArrayList<>();
}
