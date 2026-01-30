package egovframework.domain.housingType.api;

import egovframework.domain.housing.entity.Housing;
import egovframework.domain.housingType.entity.HousingType;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(access = AccessLevel.PRIVATE)
public class HousingTypeSummaryResponse {
    private Long id;
    private String housingType;

    public static HousingTypeSummaryResponse from(HousingType housingType) {
        return HousingTypeSummaryResponse.builder()
                   .id(housingType.getId())
                   .housingType(housingType.getHousingType()).build();
    }
}
