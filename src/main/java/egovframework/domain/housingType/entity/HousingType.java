package egovframework.domain.housingType.entity;

import egovframework.domain.housing.entity.Housing;
import egovframework.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class HousingType extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "housing_id", nullable = false)
    private Housing housing;
    @Column(name="housing_type", nullable = false)
    private String housingType;

    @Builder
    public HousingType(Long id, Housing housing, String housingType) {
        this.id = id;
        this.housing = housing;
        this.housingType = housingType;
    }
}
