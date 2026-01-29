package egovframework.domain.housingDetails.api;

import egovframework.domain.housingDetails.entity.HousingDetails;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(access = AccessLevel.PRIVATE)
public class HousingDetailsResponse {

    private Long id;

    private Long housingTypeId;

    private Integer roomNo;

    private Integer personNumber;

    private Double exclusiveArea;

    private Double commonArea;

    private Integer roomCount;

    private Integer floor;

    private Boolean hasElevator;

    private String heatingType;

    private Long firstDeposit;

    private Long secondDeposit;

    private Long thirdDeposit;

    private Long firstFee;

    private Long secondFee;

    private Long thirdFee;

    public static HousingDetailsResponse from(HousingDetails housingDetails) {
        return HousingDetailsResponse.builder()
                   .id(housingDetails.getId())
                   .housingTypeId(housingDetails.getHousingTypeId())
                   .roomNo(housingDetails.getRoomNo())
                   .personNumber(housingDetails.getPersonNumber())
                   .exclusiveArea(housingDetails.getExclusiveArea())
                   .commonArea(housingDetails.getCommonArea())
                   .roomCount(housingDetails.getRoomCount())
                   .floor(housingDetails.getFloor())
                   .hasElevator(housingDetails.getHasElevator())
                   .heatingType(housingDetails.getHeatingType())
                   .firstDeposit(housingDetails.getFirstDeposit())
                   .secondDeposit(housingDetails.getSecondDeposit())
                   .thirdDeposit(housingDetails.getThirdDeposit())
                   .firstFee(housingDetails.getFirstFee())
                   .secondFee(housingDetails.getSecondFee())
                   .thirdFee(housingDetails.getThirdFee())
                   .build();
    }
}
