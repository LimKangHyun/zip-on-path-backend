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

    public static HousingInfoResponse from(Housing housing) {
        return HousingInfoResponse
                   .builder()
                   .id(housing.getId())
                   .name(housing.getName())
                   .roadAddr(housing.getRoadAddr())
                   .build();
    }
}
