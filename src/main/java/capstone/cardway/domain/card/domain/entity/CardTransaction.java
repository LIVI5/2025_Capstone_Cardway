package capstone.cardway.domain.card.domain.entity;

import capstone.cardway.domain.user.domain.entity.UserCard;
import capstone.cardway.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class CardTransaction extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_card_id", nullable = false)
    private UserCard userCard; // 이 승인 내역이 속한 카드

    @Column(nullable = false)
    private LocalDateTime approvedAt; // 승인 일시

    @Column(nullable = false, precision = 10, scale = 0)
    private BigDecimal amount; // 승인 금액

    @Column(nullable = false)
    private String storeName; // 가맹점명

    @Column(nullable = false)
    private String storeType; // 가맹점업종

}
