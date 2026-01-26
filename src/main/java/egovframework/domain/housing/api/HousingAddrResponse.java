package egovframework.domain.housing.api;

import egovframework.domain.housing.entity.Housing;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class HousingAddrResponse {

    private Integer id;
    private String roadAddr;

    public static HousingAddrResponse from(Housing housing) {
        return HousingAddrResponse
                   .builder()
                   .id(housing.getId())
                   .roadAddr(housing.getRoadAddr())
                   .build();
    }
}
