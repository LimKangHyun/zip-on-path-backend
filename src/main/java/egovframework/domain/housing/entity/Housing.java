package egovframework.domain.housing.entity;

import egovframework.domain.announce.entity.Announce;
import egovframework.domain.housing.api.HousingUpdateRequest;
import egovframework.domain.housingType.entity.HousingType;
import egovframework.global.entity.BaseEntity;
import egovframework.global.parser.dto.HousingExcelRequest;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import org.locationtech.jts.geom.Point;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Housing extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 32)
    @NotNull
    private String name;

    @Column(name = "road_addr", nullable = false, length = 255)
    @NotNull
    private String roadAddr;

    @Column(name = "housing_coordinate", columnDefinition = "geometry(Point, 5186)", nullable = false)
    @NotNull
    private Point point;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "announce_id")
    private Announce announce;

    @OneToMany(mappedBy = "housing", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HousingType> housingTypes = new ArrayList<>();

    public static Housing create(HousingExcelRequest request, Announce announce) {
        Housing housing = new Housing();
        housing.name = request.housingName();
        housing.roadAddr = request.roadAddr();
        housing.point = request.point();
        housing.announce = announce;
        housing.housingTypes = new ArrayList<>();

        HousingType housingType = HousingType.create(request, housing);
        housing.addType(housingType);

        return housing;
    }

    public Housing updateHousing(HousingUpdateRequest housingUpdateRequest) {
        if (housingUpdateRequest.getName() != null) {
            this.name = housingUpdateRequest.getName();
        }
        if (housingUpdateRequest.getRoadAddr() != null) {
            this.roadAddr = housingUpdateRequest.getRoadAddr();
        }
        return this;
    }

    public double getPointX(){
        return this.point.getX();
    }

    public double getPointY(){
        return this.point.getY();
    }

    public void addType(HousingType type) {
        housingTypes.add(type);
        type.assignHousing(this);
    }
}
