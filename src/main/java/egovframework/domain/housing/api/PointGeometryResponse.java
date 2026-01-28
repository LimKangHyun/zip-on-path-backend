package egovframework.domain.housing.api;

import egovframework.domain.housing.entity.Housing;
import java.util.Map;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Builder(access = AccessLevel.PRIVATE)
@Getter
public class PointGeometryResponse {
    @Builder.Default
    private final String type = "Feature";
    private final PointGeometry geometry;
    private final Map<String, Object> properties;

    @Builder(access = AccessLevel.PRIVATE)
    @Getter
    private static class PointGeometry {
        @Builder.Default
        private final String type = "Point";
        private final double[] coordinates;

        public static PointGeometry from(Housing housing) {
            return PointGeometry.builder()
                       .coordinates(
                           new double[]{housing.getPointX(), housing.getPointY()})
                       .build();
        }
    }

    public static PointGeometryResponse from(Housing housing) {
        return PointGeometryResponse.builder()
                   .geometry(PointGeometry.from(housing))
                   .properties(Map.of(
                           "id", housing.getId(), "name", housing.getName()
                       )
                   )
                   .build();
    }
}
