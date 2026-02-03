package egovframework.domain.housing.api;

import egovframework.domain.housing.entity.Housing;
import egovframework.domain.housingDetails.api.HousingDetailsResponse;
import egovframework.domain.housingType.api.HousingTypeSummaryResponse;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
public class HousingInitResponse {

    private Long housingId;
    private String housingName;
    private String roadAddr;
    private double x;
    private double y;

    private List<HousingTypeSummaryResponse> typeList;

    private List<HousingDetailsResponse> defaultDetailsList;

    @Builder
    public HousingInitResponse(Housing housing, List<HousingTypeSummaryResponse> types, List<HousingDetailsResponse> defaultDetailsList) {
        this.housingId = housing.getId();
        this.housingName = housing.getName();
        this.roadAddr = housing.getRoadAddr();
        this.x = housing.getPointX();
        this.y = housing.getPointY();
        this.typeList = types;
        this.defaultDetailsList = defaultDetailsList;
    }
}
