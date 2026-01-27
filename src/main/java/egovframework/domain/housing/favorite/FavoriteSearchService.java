package egovframework.domain.housing.favorite;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import egovframework.domain.housing.favorite.dto.FavoriteAddrRequest;
import egovframework.domain.housing.favorite.dto.FavoriteAddrResponse;
import egovframework.domain.housing.favorite.mapper.FavoriteAddrMapper;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.GeOnPaaSErrorCode;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FavoriteSearchService {

    @Value("${API_KEY}")
    private String apiKey;

    @Value("${BASE_URL}")
    private String baseUrl;

    private final ObjectMapper objectMapper;
    private final FavoriteAddrMapper favoriteAddrMapper;

    public FavoriteAddrResponse searchFavoriteAddr(FavoriteAddrRequest req) throws CustomException {
        try {
            String encodedKeyword = URLEncoder.encode(req.keyword(), StandardCharsets.UTF_8);

            JsonNode jibunResult = callAddressApi(buildJibunAddrUrl(encodedKeyword));
            JsonNode jibunList = jibunResult.path("result").path("jusoList");

            if (jibunList.isArray() && !jibunList.isEmpty()) {
                return favoriteAddrMapper.toResponse(jibunList.get(0));
            }

            JsonNode roadResult = callAddressApi(buildRoadAddrUrl(encodedKeyword));
            JsonNode roadList = roadResult.path("result").path("jusoList");

            if (roadList.isArray() && !roadList.isEmpty()) {
                return favoriteAddrMapper.toResponse(roadList.get(0));
            }
            throw new CustomException(GeOnPaaSErrorCode.ADDRESS_NOT_FOUND);

        } catch (IOException e) {
            throw new CustomException(GeOnPaaSErrorCode.API_SERVER_ERROR);
        }
    }

    private String buildJibunAddrUrl(String keyword) {
        return baseUrl + "/jibun"
            + "?countPerPage=10"
            + "&crtfckey=" + apiKey
            + "&currentPage=1"
            + "&keyword=" + keyword
            + "&targetSrid=5186";
    }

    private String buildRoadAddrUrl(String keyword) {
        return baseUrl + "/road"
            + "?countPerPage=10"
            + "&crtfckey=" + apiKey
            + "&currentPage=1"
            + "&keyword=" + keyword
            + "&targetSrid=5186";
    }

    private JsonNode callAddressApi(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Content-type", "application/json");

        return objectMapper.readTree(conn.getInputStream());
    }
}
