package egovframework.domain.housing.favorite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import egovframework.domain.housing.favorite.app.FavoriteSearchService;
import egovframework.domain.housing.favorite.client.GeOnAddressClient;
import egovframework.domain.housing.favorite.dto.FavoriteAddrRequest;
import egovframework.domain.housing.favorite.dto.FavoriteAddrResponse;
import egovframework.domain.housing.favorite.mapper.FavoriteAddrMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class FavoriteSearchServiceTest {

    @Mock
    private GeOnAddressClient geonAddressClient;

    @Mock
    private FavoriteAddrMapper favoriteAddrMapper;

    @InjectMocks
    private FavoriteSearchService favoriteSearchService;

    @Test
    public void 지번_주소_검색_성공() throws Exception {
        // given
        String keyword = "경기 안양시 동안구 관양동 1735-6";
        FavoriteAddrRequest req = new FavoriteAddrRequest(keyword);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode apiResponse = mapper.readTree("""
            {
              "result": {
                "jusoList": [
                  {
                    "bdNm": "디에스세미콘",
                    "entX": "199312.9",
                    "entY": "551784.6"
                  }
                ]
              }
            }
            """
        );

        FavoriteAddrResponse response =
            new FavoriteAddrResponse(
                "199312.9",
                "551784.6",
                "디에스세미콘",
                "경기 안양시 동안구 관양동 1735-6번지",
                "경기 안양시 동안구 부림로170번길 41-4(관양동)");

        given(geonAddressClient.callJibun(anyString()))
            .willReturn(apiResponse);

        given(favoriteAddrMapper.toResponse(any()))
            .willReturn(response);

        // when
        FavoriteAddrResponse result =
            favoriteSearchService.searchFavoriteAddr(req);

        // then
        assertThat(result).isNotNull();
        assertThat(result.buildName()).isEqualTo("디에스세미콘");
    }

    @Test
    public void 도로명_주소_검색_성공() throws Exception {
        // given
        String keyword = "경기 안양시 동안구 부림로170번길 41-4";
        FavoriteAddrRequest req = new FavoriteAddrRequest(keyword);

        ObjectMapper mapper = new ObjectMapper();

        // 지번 검색 결과 없음
        JsonNode jibunEmptyResponse = mapper.readTree("""
        {
          "result": {
            "jusoList": []
          }
        }
        """
        );

        // 도로명 검색 성공
        JsonNode roadResponse = mapper.readTree("""
        {
          "result": {
            "jusoList": [
              {
                "bdNm": "디에스세미콘",
                "entX": "199312.9",
                "entY": "551784.6"
              }
            ]
          }
        }
        """
        );

        FavoriteAddrResponse response =
            new FavoriteAddrResponse(
                "199312.9",
                "551784.6",
                "디에스세미콘",
                "경기 안양시 동안구 관양동 1735-6번지",
                "경기 안양시 동안구 부림로170번길 41-4(관양동)"
            );

        given(geonAddressClient.callJibun(anyString()))
            .willReturn(jibunEmptyResponse);

        given(geonAddressClient.callRoad(anyString()))
            .willReturn(roadResponse);

        given(favoriteAddrMapper.toResponse(any()))
            .willReturn(response);

        // when
        FavoriteAddrResponse result =
            favoriteSearchService.searchFavoriteAddr(req);

        // then
        assertThat(result).isNotNull();
        assertThat(result.roadAddr())
            .isEqualTo("경기 안양시 동안구 부림로170번길 41-4(관양동)");
    }
}