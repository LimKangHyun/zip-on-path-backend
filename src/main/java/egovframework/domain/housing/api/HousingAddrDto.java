package egovframework.domain.housing.api;

import egovframework.domain.housing.entity.Housing;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class HousingAddrDto {

    private Integer id;
    private String roadAddr;

    public static HousingAddrDto from(Housing housing) {
        return HousingAddrDto
                   .builder()
                   .id(housing.getId())
                   .roadAddr(housing.getRoadAddr())
                   .build();
    }
}
