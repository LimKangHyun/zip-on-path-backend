package egovframework.domain.announce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class AnnounceCreateRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String type;

    @NotBlank
    private String organization;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    public AnnounceCreateRequest(String name, String type, String organization, LocalDate startDate,
        LocalDate endDate) {
        this.name = name;
        this.type = type;
        this.organization = organization;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}
