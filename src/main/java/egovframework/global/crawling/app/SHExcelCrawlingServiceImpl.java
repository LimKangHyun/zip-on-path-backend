package egovframework.global.crawling.app;

import static egovframework.global.crawling.util.CrawlingSslUtil.setupSSL;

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
import java.util.Objects;
import javax.net.ssl.HttpsURLConnection;
import lombok.RequiredArgsConstructor;
import org.jsoup.Connection.Method;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SHExcelCrawlingServiceImpl implements ExcelCrawlingService {

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void crawl(Long announceCode) {

        try {
            Path excelDir = Files.createDirectories(
                SaveDirUtil.build("excel", CrawlingSource.SH_EXCEL));

            setupSSL();

            ExcelFileInfo excelInfo = crawlLastSH(announceCode);

            if (excelInfo == null) {
                throw new CustomException(CrawlingErrorCode.CRAWLING_SERVER_ERROR);
            }

            Path savedPath = downloadExcelFile(excelInfo, excelDir);

            eventPublisher.publishEvent(
                new ExcelCreatedEvent(
                    CrawlingStatus.SH_EXCEL_SUCCESS, CrawlingSource.SH_EXCEL, savedPath
                )
            );
        } catch (Exception e) {
            throw new CustomException(CrawlingErrorCode.CRAWLING_SERVER_ERROR);
        }
    }

    private ExcelFileInfo crawlLastSH(Long announceCode) throws IOException {
        Document listDoc = Jsoup
            .connect("https://www.i-sh.co.kr/main/lay2/program/S1T297C4476/www/brd/m_247/list.do")
            .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
            .data("page", "1")
            .data("seq", announceCode.toString())
            .data("itm_seq_1", "1")
            .data("multi_itm_seq", "")
            .data("isRecrnoti", "notType1")
            .data("splyTy", "04")
            .data("annType1", "on")
            .data("srchTp", "0")
            .data("srchWord", "청년")
            .userAgent("Mozilla/5.0")
            .timeout(10000)
            .get();

        Element firstRow = listDoc.select("#listTb table tbody tr").first();
        if (firstRow == null) {
            return null;
        }

        String rawFileName = firstRow.text().trim();
        String fileName = FileNameTranslator.createSHFileNameKo(rawFileName);

        Element linkBtn = firstRow.select("td.txtL a").first();

        String onClickVal = Objects.requireNonNull(linkBtn).attr("onclick");
        String seqId = onClickVal.split("'")[1];

        Document detailDoc = Jsoup
            .connect("https://www.i-sh.co.kr/main/lay2/program/S1T297C4476/www/brd/m_247/view.do")
            .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
            .data("seq", seqId)
            .userAgent("Mozilla/5.0")
            .timeout(10000)
            .get();

        Element txtLink = detailDoc.select("a:contains(.txt)").first();
        if (txtLink == null) {
            return null;
        }

        String txtContent = Jsoup.connect("https://www.i-sh.co.kr/main/com/file/innoFD.do")
            .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
            .data("brdId", "GS0401")
            .data("seq", seqId)
            .data("fileTp", "A")
            .data("fileSeq", "18")
            .timeout(10000)
            .userAgent("Mozilla/5.0")
            .ignoreContentType(true)
            .execute()
            .body();

        String lid = txtContent.split("lid=")[1].split("\\s+")[0].trim();
        if (lid.isEmpty()) {
            return null;
        }
        String downloadUrl = "https://webhard.i-sh.co.kr/pm/linkdown.htm?lid=" + lid;

        return new ExcelFileInfo(fileName, downloadUrl);
    }

    @Override
    public Path downloadExcelFile(ExcelFileInfo excelInfo, Path excelPath) {
        try {
            if (excelInfo == null) {
                throw new CustomException(CrawlingErrorCode.CRAWLING_NO_EXCEL_LINK_FOUND);
            }

            Files.createDirectories(excelPath);

            String lid = excelInfo.downloadUrl().split("lid=")[1];

            byte[] fileBytes = Jsoup
                .connect("https://webhard.i-sh.co.kr/pm/linkdown.htm")
                .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                .header("Referer", "https://www.i-sh.co.kr/")
                .data("lid", lid)
                .data("act", "down")
                .data("linkpwd", "")
                .timeout(10000)
                .method(Method.POST)
                .userAgent("Mozilla/5.0")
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