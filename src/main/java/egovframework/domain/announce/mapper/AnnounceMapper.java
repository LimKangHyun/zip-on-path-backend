package egovframework.domain.announce.mapper;

import egovframework.domain.announce.entity.Announce;
import egovframework.domain.announce.entity.AnnounceOrg;
import egovframework.global.errorcode.CrawlingErrorCode;
import egovframework.global.errorcode.CustomException;
import egovframework.global.parser.util.DateTimeParser;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class AnnounceMapper {

    public Announce toAnnounceEntity(
        Long code, String title, String type, AnnounceOrg organization,
        String startDate, String startTime,
        String endDate, String endTime
    ) {
        if (code == null || title == null || organization == null) {
            throw new CustomException(CrawlingErrorCode.CRAWLING_PARAMETER_INVALID);
        }

        LocalDateTime startDateTime = DateTimeParser.parse(startDate + " " + startTime);
        LocalDateTime endDateTime   = DateTimeParser.parse(endDate + " " + endTime);

        return Announce.create(
            title,
            type,
            organization,
            startDateTime,
            endDateTime,
            code
        );
    }

}
