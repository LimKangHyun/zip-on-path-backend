package egovframework.domain.housing.api;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class HousingAddrDto {

    private int id;
    private String road_addr;
}
