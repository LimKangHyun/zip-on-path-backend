package egovframework.global.crawling.app;

import egovframework.global.crawling.dto.ExcelFileInfo;
import java.nio.file.Path;

public interface ExcelCrawlingService {

    void crawl(Long announceCode);

    Path downloadExcelFile(ExcelFileInfo excelInfo, Path excelPath);

}