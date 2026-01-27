package egovframework.domain.crawling.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CrawlingRunRequest {
    private String sourece; // "LH" / "SH"
}