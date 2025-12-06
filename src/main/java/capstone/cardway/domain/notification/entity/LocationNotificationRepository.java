package capstone.cardway.domain.notification.entity;

import capstone.cardway.domain.user.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface LocationNotificationRepository extends JpaRepository<LocationNotification, Long> {

    @Query("""
        SELECT ln 
        FROM LocationNotification ln 
        WHERE ln.user = :user 
          AND ln.partnerId = :partnerId 
          AND ln.notifiedAt >= :oneHourAgo
        ORDER BY ln.notifiedAt DESC
        LIMIT 1
        """)
    Optional<LocationNotification> findRecentNotification(
            @Param("user") User user,
            @Param("partnerId") Long partnerId,
            @Param("oneHourAgo") LocalDateTime oneHourAgo
    );

}
