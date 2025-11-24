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
}
