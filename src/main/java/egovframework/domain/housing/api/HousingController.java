package egovframework.domain.housing.api;

import egovframework.domain.housing.app.HousingService;
import egovframework.domain.housingDetails.app.HousingDetailsService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/housing")
@RequiredArgsConstructor
public class HousingController {

    private final HousingService housingService;
    private final HousingDetailsService housingDetailsService;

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
    public ResponseEntity<HousingInfoResponse> getHousing(@PathVariable Long id) {
        return ResponseEntity
                   .ok()
                   .body(housingService.getHousingInfo(id));
    }

    @PostMapping("/facilityFilter")
    public ResponseEntity<FeatureCollectionResponse> getFacilityFilterHousing(
        @RequestBody FacilityFilterRequest facilityFilterRequest) {
        return ResponseEntity
                   .ok()
                   .body(housingService.getFacilityFilterHousing(facilityFilterRequest));
    }

    @PutMapping
    public ResponseEntity<HousingInfoResponse> putHousing(
        @RequestBody @Valid HousingUpdateRequest housingUpdateRequest) {
        return ResponseEntity
                   .ok()
                   .body(housingService.updateHouseInfo(housingUpdateRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHousing(@PathVariable Long id) {
        housingService.deleteHousing(id);
        return ResponseEntity
                   .noContent()
                   .build();
    }

    @GetMapping("/full-housing-information")
    public ResponseEntity<HousingInitResponse> getHousingFullInformation(@RequestParam Long housingId) {
        return ResponseEntity
                   .ok()
                   .body(housingService.getHousingInitInfo(housingId));
    }
}
