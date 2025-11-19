package capstone.cardway.domain.benefit.repository;

import capstone.cardway.domain.benefit.domain.dto.UserBenefitDto;
import capstone.cardway.domain.benefit.domain.entity.Benefit;
import capstone.cardway.domain.card.domain.entity.Card;
import capstone.cardway.domain.user.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BenefitRepository extends JpaRepository<Benefit, Long>{
    @Query("SELECT new capstone.cardway.domain.benefit.domain.dto.UserBenefitDto(b.benefitId, b.benefitTitle, b.benefitComment, b.benefitIconUrl, b.category) " +
            "FROM Benefit b " +
            "WHERE b.card IN (" +
            "    SELECT uc.card FROM UserCard uc WHERE uc.user = :user" +
            ")")
    List<UserBenefitDto> findBenefitsByUserId(@Param("user")User user);

    Benefit findByCard(@Param("card")Card card);
}
