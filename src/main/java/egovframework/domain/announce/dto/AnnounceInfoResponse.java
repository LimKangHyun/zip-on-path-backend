package egovframework.domain.announce.dto;

import egovframework.domain.announce.entity.Announce;
import egovframework.domain.announce.entity.AnnounceOrg;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AnnounceInfoResponse {

    private Long id;

    private String name;

    private String type;

    private AnnounceOrg organization;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    public static AnnounceInfoResponse from(Announce announce) {
        return AnnounceInfoResponse.builder().id(announce.getId()).name(announce.getName())
                   .type(announce.getType()).organization(announce.getOrganization())
                   .startDate(announce.getStartDate()).endDate(announce.getEndDate()).build();
    }

}
