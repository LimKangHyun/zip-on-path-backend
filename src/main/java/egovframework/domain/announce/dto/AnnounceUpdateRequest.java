package egovframework.domain.announce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class AnnounceUpdateRequest {

    @NotNull
    private Integer id;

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
}