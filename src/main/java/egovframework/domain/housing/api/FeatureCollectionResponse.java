package egovframework.domain.housing.api;

import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(access = AccessLevel.PRIVATE)
public class FeatureCollectionResponse {
    @Builder.Default
    private final String type = "FeatureCollection";
    private final List<PointGeometryResponse> features;
    private final Map<String, Object> properties;

    public static FeatureCollectionResponse of(List<PointGeometryResponse> features, String layerName) {
        return FeatureCollectionResponse.builder()
                   .features(features)
                   .properties(Map.of("name", layerName))
                   .build();
    }
}
