package egovframework.domain.crawling.api;

import egovframework.domain.crawling.app.CrawlingService;
import egovframework.domain.crawling.dto.CrawlingRunResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/crawling")
@RequiredArgsConstructor
public class CrawlingController {

    private final CrawlingService crawlingService;

    @PostMapping("/run")
    public ResponseEntity<CrawlingRunResponse> run() {
        return ResponseEntity
                   .ok()
                   .body(crawlingService.run());
    }


}
