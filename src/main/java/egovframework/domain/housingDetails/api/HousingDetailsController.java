package egovframework.domain.housingDetails.api;

import egovframework.domain.housingDetails.app.HousingDetailsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/housing-details")
@RequiredArgsConstructor
public class HousingDetailsController {

    private final HousingDetailsService housingDetailsService;

    @GetMapping("/{id}")
    public ResponseEntity<HousingDetailsResponse> getHousingDetails(@PathVariable Long id) {
        HousingDetailsResponse housingDetailsReponse = housingDetailsService.getHousingDetails(id);
        return ResponseEntity.ok(housingDetailsReponse);
    }

    @GetMapping
    public ResponseEntity<HousingDetailsListResponse> getHousingDetailsList() {
        HousingDetailsListResponse housingDetailsListResponse = housingDetailsService.getHousingDetailsList();
        return ResponseEntity.ok(housingDetailsListResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HousingDetailsUpdateResponse> putHousingDetails(@PathVariable Long id,
        @RequestBody @Valid HousingDetailsUpdateRequest housingDetailsPutRequest) {
        HousingDetailsUpdateResponse housingDetailsResponse = housingDetailsService.updateHousingDetails(
            id, housingDetailsPutRequest);
        return ResponseEntity.ok(housingDetailsResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHousingDetails(@PathVariable Long id) {
        housingDetailsService.deleteHousingDetails(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(params = "housingTypeId")
    public ResponseEntity<HousingDetailsListResponse> getHousingDetailsByHousingType(@RequestParam Long housingTypeId) {
        HousingDetailsListResponse housingDetailsList = housingDetailsService.getHousingDetailsByHousingType(housingTypeId);
        return ResponseEntity.ok(housingDetailsList);
    }
}
