package egovframework.domain.housing.api;

import egovframework.domain.housing.entity.Housing;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class HousingInfoResponse {

    private Long id;

    private String name;

    private String roadAddr;

    @Min(value = 0, message = "금액은 0원 이상이어야 합니다.")
    private Long firstDeposit;

    @Min(value = 0, message = "금액은 0원 이상이어야 합니다.")
    private Long secondDeposit;

    @Min(value = 0, message = "금액은 0원 이상이어야 합니다.")
    private Long thirdDeposit;

    @Min(value = 0, message = "금액은 0원 이상이어야 합니다.")
    private Long firstFee;

    @Min(value = 0, message = "금액은 0원 이상이어야 합니다.")
    private Long secondFee;

    @Min(value = 0, message = "금액은 0원 이상이어야 합니다.")
    private Long thirdFee;

    public static HousingInfoResponse from(Housing housing) {
        return HousingInfoResponse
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
