package egovframework.domain.housing.favorite.api;

import egovframework.domain.housing.favorite.app.FavoriteSearchService;
import egovframework.domain.housing.favorite.dto.FavoriteAddrRequest;
import egovframework.domain.housing.favorite.dto.FavoriteAddrResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class FavoriteSearchController {

    private final FavoriteSearchService favoriteSearchService;

    @PostMapping("/favorite")
    public FavoriteAddrResponse favoriteSearch(@RequestBody FavoriteAddrRequest request) {
        return favoriteSearchService.searchFavoriteAddr(request);
    }
}
