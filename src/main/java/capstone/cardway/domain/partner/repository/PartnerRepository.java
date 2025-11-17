package capstone.cardway.domain.partner.repository;

import capstone.cardway.domain.partner.domain.entity.Partner;
import capstone.cardway.domain.user.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PartnerRepository extends JpaRepository <Partner , Long> {
    @Query("SELECT p FROM Partner p " +
            "WHERE p.category IN (" +
            "    SELECT b.category FROM Benefit b " +
            "    WHERE b.card IN (" +
            "        SELECT uc.card FROM UserCard uc WHERE uc.user = :user" +
            "    )" +
            ")")
    List<Partner> findPartnersWithBenefitsByUser(@Param("user") User user);
}
