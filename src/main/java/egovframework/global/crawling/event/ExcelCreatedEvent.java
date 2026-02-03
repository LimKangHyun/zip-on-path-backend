package egovframework.global.crawling.event;

import egovframework.global.crawling.util.CrawlingSource;
import egovframework.global.crawling.util.CrawlingStatus;
import java.nio.file.Path;

public record ExcelCreatedEvent(
    CrawlingStatus crawlingStatus,
    CrawlingSource source,
    Path excelPath
) { }