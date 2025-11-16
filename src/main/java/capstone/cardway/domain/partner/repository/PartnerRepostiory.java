package capstone.cardway.domain.partner.repository;

import capstone.cardway.domain.partner.domain.entity.Partner;
import capstone.cardway.domain.user.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PartnerRepostiory extends JpaRepository <Partner , Long> {
    @Query("SELECT DISTINCT p FROM Partner p " +
            "JOIN p.category c " +
            "JOIN c.benefits b " + // (Benefit과 Category의 관계)
            "JOIN b.card ca " +   // (Benefit과 Card의 관계)
            "JOIN ca.userCard uc " + // (Card와 UserCard의 관계 - Card 엔티티에 @OneToMany List<UserCard> userCards; 가 있어야 함)
            "WHERE uc.user = :user")
    List<Partner> findPartnersByUserBenefits(@Param("user") User user);
}
