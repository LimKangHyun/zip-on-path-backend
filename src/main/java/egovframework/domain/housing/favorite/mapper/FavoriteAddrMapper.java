package egovframework.domain.housing.favorite.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import egovframework.domain.housing.favorite.dto.FavoriteAddrResponse;
import org.springframework.stereotype.Component;

@Component
public class FavoriteAddrMapper {

    public FavoriteAddrResponse toResponse(JsonNode juso) {
        return new FavoriteAddrResponse(
            juso.path("buildX").asText(),
            juso.path("buildY").asText(),
            juso.path("buildName").asText(),
            juso.path("buildAddr").asText(),
            juso.path("jibunAddr").asText(null),
            juso.path("roadAddr").asText(null)
        );
    }
}
