package egovframework.domain.announce.api;

import egovframework.domain.announce.app.AnnounceService;
import egovframework.domain.announce.dto.AnnounceCreateRequest;
import egovframework.domain.announce.dto.AnnounceUpdateRequest;
import egovframework.domain.announce.entity.Announce;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
    public ResponseEntity<?> getAnnounceList() {
        List<Announce> announceList = announceService.getAnnounceList();
        return ResponseEntity
            .ok()
            .header("api", "")
            .body(Map.of("result", announceList));
    }

    @PutMapping("/put")
    public ResponseEntity<?> putAnnounce(AnnounceUpdateRequest request) {
        announceService.updateAnnounce(request);
        return ResponseEntity
            .ok()
            .header("api", "announce")
            .body(Map.of("result", ""));
    }
    @PostMapping("/post")
    public ResponseEntity<?> postAnnounce(AnnounceCreateRequest request) {
        announceService.createAnnounce(request);
        return ResponseEntity
            .ok()
            .header("api", "announce")
            .body(Map.of("result", ""));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteAnnounce(int announceId) {
        announceService.deleteAnnounce(announceId);
        return ResponseEntity
            .ok()
            .header("api", "announce")
            .body(Map.of("result", ""));
    }

}
