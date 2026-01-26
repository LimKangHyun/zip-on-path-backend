package egovframework.domain.housing.entity;

import egovframework.domain.housing.api.HousingUpdateRequest;
import egovframework.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Housing extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "road_addr")
    private String roadAddr;

    @Column(name = "first_deposit")
    private Long firstDeposit;

    @Column(name = "second_deposit")
    private Long secondDeposit;

    @Column(name = "third_deposit")
    private Long thirdDeposit;

    @Column(name = "first_fee")
    private Long firstFee;

    @Column(name = "second_fee")
    private Long secondFee;

    @Column(name = "third_fee")
    private Long thirdFee;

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
}
