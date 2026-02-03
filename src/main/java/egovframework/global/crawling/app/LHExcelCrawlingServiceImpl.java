package egovframework.global.crawling.app;

import egovframework.global.crawling.dto.ExcelFileInfo;
import egovframework.global.crawling.event.ExcelCreatedEvent;
import egovframework.global.crawling.util.CrawlingSource;
import egovframework.global.crawling.util.CrawlingStatus;
import egovframework.global.crawling.util.FileNameTranslator;
import egovframework.global.crawling.util.SaveDirUtil;
import egovframework.global.errorcode.CrawlingErrorCode;
import egovframework.global.errorcode.CustomException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.net.ssl.HttpsURLConnection;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LHExcelCrawlingServiceImpl implements ExcelCrawlingService {

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void crawl(Long announceCode) {
        System.out.println("🚀 [LHExcelCrawlingService] crawl 시작");

        try {
            System.out.println("📁 excel 디렉토리 생성 시작");
            Path excelDir = Files.createDirectories(
                SaveDirUtil.build("excel", CrawlingSource.LH_EXCEL)
            );
            ExcelFileInfo excelInfo = crawlLastLH(announceCode);
            System.out.println("📄 crawlLastLH 결과 = " + excelInfo);

            Path savedPath = downloadExcelFile(excelInfo, excelDir);

            eventPublisher.publishEvent(
                new ExcelCreatedEvent(
                    CrawlingStatus.LH_EXCEL_SUCCESS,
                    CrawlingSource.LH_EXCEL,
                    savedPath
                )
            );

        } catch (Exception e) {
            throw new CustomException(CrawlingErrorCode.CRAWLING_EXCEL_DOWNLOAD_FAILED);
        }
    }

    private ExcelFileInfo crawlLastLH(Long announceCode) throws IOException {

        Document detailDoc = Jsoup
            .connect("https://apply.lh.or.kr/lhapply/apply/wt/wrtanc/selectWrtancInfo.do")
            .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
            .data("panId", announceCode.toString())
            .data("ccrCnntSysDsCd", "03")
            .data("uppAisTpCd", "13")
            .data("aisTpCd", "26")
            .data("mi", "1026")
            .data("netbgn", "prwrt")
            .userAgent("Mozilla/5.0")
            .timeout(10000)
            .get();

        Element excelLink = detailDoc.select("a:contains(.xlsx)").first();

        if (excelLink == null) {
            throw new CustomException(CrawlingErrorCode.CRAWLING_NO_EXCEL_LINK_FOUND);
        }

        String rawFileName = excelLink.text();
        String fileName = FileNameTranslator.createLHFileNameKo(rawFileName);
        String fileId = excelLink.attr("href").split("'")[1];
        String downloadUrl =
            "https://apply.lh.or.kr/lhapply/lhFile.do?fileid=" + fileId;

        return new ExcelFileInfo(fileName, downloadUrl);
    }

    @Override
    public Path downloadExcelFile(ExcelFileInfo excelInfo, Path excelPath) {
        try {
            if (excelInfo == null) {
                throw new CustomException(CrawlingErrorCode.CRAWLING_NO_EXCEL_LINK_FOUND);
            }

            Files.createDirectories(excelPath);

            byte[] fileBytes = Jsoup.connect(excelInfo.downloadUrl())
                .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                .ignoreContentType(true)
                .maxBodySize(0)
                .execute()
                .bodyAsBytes();

            Path targetPath = excelPath.resolve(excelInfo.fileName());
            Files.write(targetPath, fileBytes);

            return targetPath;

        } catch (Exception e) {
            throw new CustomException(CrawlingErrorCode.CRAWLING_EXCEL_DOWNLOAD_FAILED);
        }
    }
}