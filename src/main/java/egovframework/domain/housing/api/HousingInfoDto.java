package egovframework.domain.housing.api;

import egovframework.domain.housing.entity.Housing;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class HousingInfoDto {

    private Integer id;
    private String name;
    private String roadAddr;
    private Long firstDeposit;
    private Long secondDeposit;
    private Long thirdDeposit;
    private Long firstFee;
    private Long secondFee;
    private Long thirdFee;

    public static HousingInfoDto from(Housing housing) {
        return HousingInfoDto
                   .builder()
                   .id(housing.getId())
                   .name(housing.getName())
                   .roadAddr(housing.getRoadAddr())
                   .firstDeposit(housing.getFirstDeposit())
                   .secondDeposit(housing.getSecondDeposit())
                   .thirdDeposit(housing.getThirdDeposit())
                   .firstFee(housing.getFirstFee())
                   .secondFee(housing.getSecondFee())
                   .thirdFee(housing.getThirdFee())
                   .build();
    }
}
