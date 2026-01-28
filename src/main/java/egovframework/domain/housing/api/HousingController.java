package egovframework.domain.housing.api;

import egovframework.domain.housing.app.HousingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/housing")
@RequiredArgsConstructor
public class HousingController {

    private final HousingService housingService;

    @GetMapping("/point-layer")
    public ResponseEntity<FeatureCollectionResponse> getHousingGeoJsonList(){
        return ResponseEntity
                   .ok()
                   .body(housingService.getFeatureCollection());
    }

    @GetMapping("/location")
    public ResponseEntity<List<HousingAddrResponse>> getHousingLocationList() {
        return ResponseEntity
                   .ok()
                   .body(housingService.getHousingLocationList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HousingInfoResponse> getHousing(@PathVariable Integer id) {
        return ResponseEntity
                   .ok()
                   .body(housingService.getHousingInfo(id));
    }

    @PutMapping
    public ResponseEntity<HousingInfoResponse> putHousing(
        @RequestBody @Valid HousingUpdateRequest housingUpdateRequest) {
        return ResponseEntity
                   .ok()
                   .body(housingService.updateHouseInfo(housingUpdateRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHousing(@PathVariable Integer id) {
        housingService.deleteHousing(id);
        return ResponseEntity
                   .noContent()
                   .build();
    }
}
