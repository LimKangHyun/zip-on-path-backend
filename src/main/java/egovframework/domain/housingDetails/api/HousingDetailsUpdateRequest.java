package egovframework.domain.housingDetails.api;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HousingDetailsUpdateRequest {

    private Long id;

    @Min(value = 0, message = "주택형 id는 0 이상의 정수입니다")
    private Long housingTypeId;

    @Min(value = 0, message = "호실은 0 이상의 정수입니다")
    private Integer roomNo;

    @Min(value = 0, message = "사람 수는 0 이상의 정수입니다")
    private Integer personNumber;

    @Min(value = 0, message = "면적은 0이상의 실수입니다")
    private Double exclusiveArea;

    @Min(value = 0, message = "면적은 0이상의 실수입니다")
    private Double commonArea;

    @Min(value = 0, message = "방 수는 0이상의 정수입니다")
    private Integer roomCount;

    @Min(value = 0, message = "층 수는 0이상의 정수입니다")
    private Integer floor;

    private Boolean hasElevator;

    private String heatingType;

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
}
