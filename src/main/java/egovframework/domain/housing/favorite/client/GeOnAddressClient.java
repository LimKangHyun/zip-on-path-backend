package egovframework.domain.housing.favorite.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.GeOnPaaSErrorCode;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GeOnAddressClient {

    @Value("${API_KEY}")
    private String apiKey;

    @Value("${BASE_URL}")
    private String baseUrl;

    private final ObjectMapper objectMapper;

    public JsonNode callJibun(String keyword) throws IOException {
        return callApi(buildUrl("/jibun", keyword));
    }

    public JsonNode callRoad(String keyword) throws IOException {
        return callApi(buildUrl("/road", keyword));
    }

    public JsonNode callApi(String urlString) throws IOException {

        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Content-type", "application/json");

        return objectMapper.readTree(conn.getInputStream());
    }

    private String buildUrl(String type, String keyword) {
        return baseUrl + type
            + "?countPerPage=10"
            + "&crtfckey=" + apiKey
            + "&currentPage=1"
            + "&keyword=" + URLEncoder.encode(keyword, StandardCharsets.UTF_8)
            + "&targetSrid=5186";
    }

}
