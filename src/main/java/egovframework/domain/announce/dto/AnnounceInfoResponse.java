package egovframework.domain.announce.dto;

import egovframework.domain.announce.entity.Announce;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AnnounceInfoResponse {

    private Long id;

    private String name;

    private String type;

    private String organization;

    private LocalDate startDate;

    private LocalDate endDate;

    public static AnnounceInfoResponse from(Announce announce) {
        return AnnounceInfoResponse.builder().id(announce.getId()).name(announce.getName())
                   .type(announce.getType()).organization(announce.getOrganization())
                   .startDate(announce.getStartDate()).endDate(announce.getEndDate()).build();
    }

}
