package egovframework.domain.housing.favorite.app;

import com.fasterxml.jackson.databind.JsonNode;
import egovframework.domain.housing.favorite.client.GeOnAddressClient;
import egovframework.domain.housing.favorite.dto.FavoriteAddrRequest;
import egovframework.domain.housing.favorite.dto.FavoriteAddrResponse;
import egovframework.domain.housing.favorite.mapper.FavoriteAddrMapper;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.GeOnPaaSErrorCode;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FavoriteSearchService {

    private final GeOnAddressClient geonAddressClient;
    private final FavoriteAddrMapper favoriteAddrMapper;

    public FavoriteAddrResponse searchFavoriteAddr(FavoriteAddrRequest req) {

        JsonNode juso = findAddress(req.keyword());
        return favoriteAddrMapper.toResponse(juso);

    }

    private JsonNode findAddress(String keyword) throws CustomException {
        try {
            JsonNode jibunList = geonAddressClient
                .callJibun(keyword)
                .path("result")
                .path("jusoList");

            if (jibunList.isArray() && !jibunList.isEmpty()) {
                return jibunList.get(0);
            }

            JsonNode roadList = geonAddressClient
                .callRoad(keyword)
                .path("result")
                .path("jusoList");

            if (roadList.isArray() && !roadList.isEmpty()) {
                return roadList.get(0);
            }

            throw new CustomException(GeOnPaaSErrorCode.ADDRESS_NOT_FOUND);

        } catch (IOException e) {
            throw new CustomException(GeOnPaaSErrorCode.API_SERVER_ERROR);
        }
    }
}