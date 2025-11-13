package capstone.cardway.domain.benefit.domain.entity;

import capstone.cardway.domain.card.domain.entity.Card;
import capstone.cardway.domain.category.domain.entity.Category;
import capstone.cardway.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "benefits")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Benefit extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "benefit_id")
    private Long benefitId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @Column(name = "benefit_title", nullable = false)
    private String benefitTitle;

    @Column(name = "benefit_comment", columnDefinition = "LONGTEXT")
    private String benefitComment;

    @Column(name = "benefit_icon_url")
    private String benefitIconUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
}
