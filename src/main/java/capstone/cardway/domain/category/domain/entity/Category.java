package capstone.cardway.domain.category.domain.entity;

import capstone.cardway.domain.benefit.domain.entity.Benefit;
import capstone.cardway.domain.partner.domain.entity.Partner;
import capstone.cardway.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "category")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "category_name", nullable = false)
    private String categoryName;

    @Column(name = "category_code")
    private String categoryCode;

    @Column(name = "category_image_url")
    private String CategoryImageUrl;

    @OneToMany(mappedBy = "category")
    private List<Benefit> benefits = new ArrayList<>();

    @OneToMany(mappedBy = "category")
    private List<Partner> partners = new ArrayList<>();
}