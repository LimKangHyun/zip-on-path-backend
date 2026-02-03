package egovframework.global.crawling.event;

import egovframework.global.crawling.util.CrawlingSource;
import egovframework.global.crawling.util.CrawlingStatus;
import java.nio.file.Path;

public record CsvCreatedEvent(
    CrawlingStatus crawlingStatus,
    CrawlingSource source,
    Path csvFilePath
) {}