package egovframework.domain.housing.api;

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
}
