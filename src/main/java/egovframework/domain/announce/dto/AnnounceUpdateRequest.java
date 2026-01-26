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
    private int id;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    public AnnounceUpdateRequest(int id, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}