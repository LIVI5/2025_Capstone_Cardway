package capstone.cardway.domain.partner.repository;

import capstone.cardway.domain.partner.api.dto.PartnerDto;
import capstone.cardway.domain.partner.domain.entity.Partner;
import capstone.cardway.domain.user.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PartnerRepository extends JpaRepository <Partner , Long> {
    @Query("SELECT NEW capstone.cardway.domain.partner.api.dto.PartnerDto(p.partnerName, p.category.categoryCode) FROM Partner p " +
            "WHERE p.category IN (" +
            "    SELECT b.category FROM Benefit b " +
            "    WHERE b.card IN (" +
            "        SELECT uc.card FROM UserCard uc WHERE uc.user = :user AND uc.isMain = true" +
            "    )" +
            ")")
    List<PartnerDto> findPartnersWithBenefitsByUser(@Param("user") User user);

    // 현재 위치 기준 주변 가맹점 찾기
    @Query(value = """
        SELECT p.*, 
               (6371 * acos(
                   cos(radians(:latitude)) * 
                   cos(radians(p.latitude)) * 
                   cos(radians(p.longitude) - radians(:longitude)) + 
                   sin(radians(:latitude)) * 
                   sin(radians(p.latitude))
               )) AS distance
        FROM partner p
        WHERE p.latitude IS NOT NULL 
          AND p.longitude IS NOT NULL
        HAVING distance <= :radiusKm
        ORDER BY distance
        """, nativeQuery = true)
    List<Partner> findNearbyPartners(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusKm") double radiusKm
    );

    @Query("SELECT p FROM Partner p WHERE p.category.categoryCode = :categoryCode")
    List<Partner> findByCategoryCategoryCode(@Param("categoryCode") String categoryCode);
}
