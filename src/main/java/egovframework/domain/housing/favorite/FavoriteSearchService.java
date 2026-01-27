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
            String urlString =
                baseUrl + "?countPerPage=10&crtfckey=" + apiKey + "&currentPage=1&keyword="
                    + encodedKeyword + "&targetSrid=5186";
            ;

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Content-type", "application/json");

            JsonNode root = objectMapper.readTree(conn.getInputStream());
            JsonNode jusoList = root.path("result").path("jusoList");

            if (!jusoList.isArray() || jusoList.isEmpty()) {
                throw new CustomException(GeOnPaaSErrorCode.ADDRESS_NOT_FOUND);
            }

            return favoriteAddrMapper.toResponse(jusoList.get(0));

        } catch (IOException e) {
            throw new CustomException(GeOnPaaSErrorCode.API_SERVER_ERROR);
        }
    }
}
