package egovframework.domain.housing.entity;

import egovframework.domain.announce.entity.Announce;
import egovframework.domain.housing.api.HousingUpdateRequest;
import egovframework.global.entity.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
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

    @Column(name = "first_deposit", nullable = false)
    @NotNull
    private Long firstDeposit;

    @Column(name = "second_deposit")
    private Long secondDeposit;

    @Column(name = "third_deposit")
    private Long thirdDeposit;

    @Column(name = "first_fee", nullable = false)
    @NotNull
    private Long firstFee;

    @Column(name = "second_fee")
    private Long secondFee;

    @Column(name = "third_fee")
    private Long thirdFee;

    @Column(name = "housing_coordinate", columnDefinition = "geometry(Point, 4326)", nullable = false)
    @NotNull
    private Point point;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "announce_id")
    private Announce announce;

    public Housing updateHousing(HousingUpdateRequest housingUpdateRequest) {
        if (housingUpdateRequest.getName() != null) {
            this.name = housingUpdateRequest.getName();
        }
        if (housingUpdateRequest.getRoadAddr() != null) {
            this.roadAddr = housingUpdateRequest.getRoadAddr();
        }
        if (housingUpdateRequest.getFirstDeposit() != null) {
            this.firstDeposit = housingUpdateRequest.getFirstDeposit();
        }
        if (housingUpdateRequest.getSecondDeposit() != null) {
            this.secondDeposit = housingUpdateRequest.getSecondDeposit();
        }
        if (housingUpdateRequest.getThirdDeposit() != null) {
            this.thirdDeposit = housingUpdateRequest.getThirdDeposit();
        }
        if (housingUpdateRequest.getFirstFee() != null) {
            this.firstFee = housingUpdateRequest.getFirstFee();
        }
        if (housingUpdateRequest.getSecondFee() != null) {
            this.secondFee = housingUpdateRequest.getSecondFee();
        }
        if (housingUpdateRequest.getThirdFee() != null) {
            this.thirdFee = housingUpdateRequest.getThirdFee();
        }
        return this;
    }

    public double getPointX(){
        return this.point.getX();
    }

    public double getPointY(){
        return this.point.getY();
    }
}
