package capstone.cardway.domain.notification.entity;

import capstone.cardway.domain.user.domain.entity.User;
import capstone.cardway.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "location_notification",
        indexes = {
                @Index(name = "idx_user_partner_time",
                        columnList = "user_id, partner_id, notified_at")
        })
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class LocationNotification extends BaseEntity {

    // 알림 내역 저장 -> 동일 가맹점 1시간에 1번만
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "partner_id", nullable = false)
    private Long partnerId;  // Partner 엔티티와 직접 연결하지 않고 ID만 저장

    @Column(name = "partner_name", nullable = false)
    private String partnerName;

    @Column(name = "notified_at", nullable = false)
    private LocalDateTime notifiedAt;

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

}
