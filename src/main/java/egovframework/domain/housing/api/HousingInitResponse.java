package egovframework.domain.housing.api;

import egovframework.domain.housing.entity.Housing;
import egovframework.domain.housingDetails.api.HousingDetailsResponse;
import egovframework.domain.housingType.api.HousingTypeSummaryResponse;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(access = AccessLevel.PRIVATE)
public class HousingInitResponse {

    private Long housingId;
    private String housingName;
    private String roadAddr;

    private List<HousingTypeSummaryResponse> typeList;

    private HousingDetailsResponse defaultDetails;

    @Builder
    public HousingInitResponse(Housing housing, List<HousingTypeSummaryResponse> types, HousingDetailsResponse defaultDetails) {
        this.housingId = housing.getId();
        this.housingName = housing.getName();
        this.roadAddr = housing.getRoadAddr();
        this.typeList = types;
        this.defaultDetails = defaultDetails;
    }
}
