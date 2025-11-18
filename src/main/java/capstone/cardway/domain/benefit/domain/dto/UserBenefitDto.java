package capstone.cardway.domain.benefit.domain.dto;

import capstone.cardway.domain.category.domain.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserBenefitDto {
    private long benefitId;
    private String benefitTitle;
    private String benefitComment;
    private String benefitIconUrl;
    private Category category;
}
