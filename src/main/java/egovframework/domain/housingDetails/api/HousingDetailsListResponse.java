package egovframework.domain.housingDetails.api;

import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(access = AccessLevel.PRIVATE)
public class HousingDetailsListResponse {

    private List<HousingDetailsResponse> housingDetailsInfoResponseList;

    public static HousingDetailsListResponse from(
        List<HousingDetailsResponse> housingDetailsInfoList) {
        return HousingDetailsListResponse.builder()
                   .housingDetailsInfoResponseList(housingDetailsInfoList)
                   .build();
    }
}
