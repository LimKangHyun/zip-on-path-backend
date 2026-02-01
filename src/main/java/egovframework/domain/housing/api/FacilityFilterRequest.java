package egovframework.domain.housing.api;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class FacilityFilterRequest {

    private String district;

    private List<String> facilityCategory;

    private int radius;
}
