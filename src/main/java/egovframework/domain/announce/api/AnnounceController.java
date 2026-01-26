package egovframework.domain.announce.api;

import egovframework.domain.announce.app.AnnounceService;
import egovframework.domain.announce.dto.AnnounceCreateRequest;
import egovframework.domain.announce.dto.AnnounceInfoResponse;
import egovframework.domain.announce.dto.AnnounceUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/announce")
@RequiredArgsConstructor
public class AnnounceController {

    private final AnnounceService announceService;

    @GetMapping("/get")
    public ResponseEntity<List<AnnounceInfoResponse>> getAnnounceList() {
        return ResponseEntity
                   .ok()
                   .body(announceService.getAnnounceList());
    }

    @PutMapping("/put")
    public ResponseEntity<AnnounceInfoResponse> putAnnounce(AnnounceUpdateRequest request) {
        return ResponseEntity
                   .ok()
                   .body(announceService.updateAnnounce(request));
    }

    @PostMapping("/post")
    public ResponseEntity<AnnounceInfoResponse> postAnnounce(AnnounceCreateRequest request) {
        return ResponseEntity
                   .ok()
                   .body(announceService.createAnnounce(request));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteAnnounce(@PathVariable Integer id) {
        announceService.deleteAnnounce(id);
        return ResponseEntity
                   .noContent()
                   .build();
    }

}
