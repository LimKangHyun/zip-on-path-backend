package egovframework.domain.housingType.entity;

import egovframework.domain.housing.entity.Housing;
import egovframework.domain.housingDetails.entity.HousingDetails;
import egovframework.global.entity.BaseEntity;
import egovframework.global.parser.dto.HousingExcelRequest;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor
public class HousingType extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "housing_id", nullable = false)
    private Housing housing;

    @Column(name="housing_type")
    private String housingType;

    @OneToMany(mappedBy = "housingType", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HousingDetails> housingDetails = new ArrayList<>();

    public static HousingType create(HousingExcelRequest request, Housing housing) {

        HousingType housingType = new HousingType();
        housingType.housingType = request.housingType();
        housingType.housingDetails = new ArrayList<>();

        HousingDetails housingDetails = HousingDetails.create(request, housingType);
        housingType.addDetail(housingDetails);

        return housingType;
    }

    public void assignHousing(Housing housing) {
        this.housing = housing;
    }

    public void addDetail(HousingDetails details) {
        housingDetails.add(details);
        details.assignHousingType(this);

    }
}
