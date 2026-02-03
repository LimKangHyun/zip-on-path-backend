package egovframework.global.crawling.dto;

import egovframework.global.crawling.util.CrawlingSource;
import egovframework.global.crawling.util.CrawlingStatus;

public record AnnounceCrawlResponse(
    Long code,
    String title,
    String startDate,
    String startTime,
    String endDate,
    String endTime,
    CrawlingSource source,
    CrawlingStatus status
) {}
