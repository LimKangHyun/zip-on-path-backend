package egovframework.domain.housingType.api;

import egovframework.domain.housing.api.HousingInfoResponse;
import egovframework.domain.housingDetails.api.HousingDetailsResponse;
import egovframework.domain.housingType.entity.HousingType;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(access = AccessLevel.PRIVATE)
public class HousingTypeResponse {

    private Long id;
    private HousingInfoResponse housing;
    private String housingType;

    public static HousingTypeResponse from(HousingType housingType){
        return HousingTypeResponse.builder()
                   .id(housingType.getId())
                   .housing(HousingInfoResponse.from(housingType.getHousing()))
                   .housingType(housingType.getHousingType())
                   .build();
    }
}
