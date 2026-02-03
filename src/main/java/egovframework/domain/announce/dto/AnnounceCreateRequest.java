package egovframework.domain.announce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AnnounceCreateRequest {

    @NotBlank
    private Long code;

    @NotBlank
    private String name;

    @NotBlank
    private String type;

    @NotBlank
    private String organization;

    @NotNull
    private LocalDateTime startDate;

    @NotNull
    private LocalDateTime endDate;

    public AnnounceCreateRequest(Long code, String name, String type, String organization, LocalDateTime startDate,
        LocalDateTime endDate) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.organization = organization;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}
