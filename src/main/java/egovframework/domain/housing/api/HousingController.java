package egovframework.domain.housing.api;

import egovframework.domain.housing.app.HousingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/housing")
@RequiredArgsConstructor
public class HousingController {

    private final HousingService housingService;

    @GetMapping("/location")
    public ResponseEntity<List<HousingAddrDto>> getHousingLocationList(){
        return ResponseEntity
                .ok()
                .body(housingService.getHouingLocatoinList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HousingInfoDto> getHouseInfo(@PathVariable Integer id){
        return ResponseEntity
                .ok()
                .body(housingService.getHousingInfo(id));
    }

    @PutMapping("/")
    public ResponseEntity<HousingInfoDto> putHouseInfo(@RequestBody HousingUpdateDto housingUpdateDto){
        return ResponseEntity
                .ok()
                .body(housingService.updateHouseInfo(housingUpdateDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHousing(@PathVariable Integer id){
        housingService.deleteHousing(id);
        return ResponseEntity
                .noContent()
                .build();
    }
}
