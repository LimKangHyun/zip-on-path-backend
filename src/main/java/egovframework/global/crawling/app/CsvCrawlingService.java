package egovframework.global.crawling.app;

import egovframework.global.crawling.dto.AnnounceCrawlResponse;
import java.nio.file.Path;

public interface CsvCrawlingService {

    void crawl();

    Path writeCsv(AnnounceCrawlResponse response);
}
