package egovframework.domain.housing.entity;

import egovframework.domain.housing.api.HousingAddrDto;
import egovframework.domain.housing.api.HousingInfoDto;
import egovframework.domain.housing.api.HousingUpdateDto;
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

    @Column(name="name")
    private String name;

    @Column(name="road_addr")
    private String roadAddr;

    @Column(name="first_deposit")
    private Long firstDeposit;

    @Column(name="second_deposit")
    private Long secondDeposit;

    @Column(name="third_deposit")
    private Long thirdDeposit;

    @Column(name="first_fee")
    private Long firstFee;

    @Column(name="second_fee")
    private Long secondFee;

    @Column(name="third_fee")
    private Long thirdFee;

    public HousingAddrDto toHousingAddrDto() {
        return HousingAddrDto
                .builder()
                .id(this.id)
                .road_addr(this.roadAddr)
                .build();
    }

    public HousingInfoDto toHousingInfoDto() {
        return HousingInfoDto
                .builder()
                .id(this.id)
                .name(this.name)
                .roadAddr(this.roadAddr)
                .firstDeposit(this.firstDeposit)
                .secondDeposit(this.secondDeposit)
                .thirdDeposit(this.thirdDeposit)
                .firstFee(this.firstFee)
                .secondFee(this.secondFee)
                .thirdFee(this.thirdFee)
                .build();
    }

    public Housing updateHousing(HousingUpdateDto housingUpdateDto) {
        if(housingUpdateDto.getName() != null)
            this.name =  housingUpdateDto.getName();
        if(housingUpdateDto.getRoadAddr() != null)
            this.roadAddr = housingUpdateDto.getRoadAddr();
        if(housingUpdateDto.getFirstDeposit() != null)
            this.firstDeposit = housingUpdateDto.getFirstDeposit();
        if(housingUpdateDto.getSecondDeposit() != null)
            this.secondDeposit = housingUpdateDto.getSecondDeposit();
        if(housingUpdateDto.getThirdDeposit() != null)
            this.thirdDeposit = housingUpdateDto.getThirdDeposit();
        if(housingUpdateDto.getFirstFee() != null)
            this.firstFee = housingUpdateDto.getFirstFee();
        if(housingUpdateDto.getSecondFee() != null)
            this.secondFee = housingUpdateDto.getSecondFee();
        if(housingUpdateDto.getThirdFee() != null)
            this.thirdFee = housingUpdateDto.getThirdFee();
        return this;
    }
}
