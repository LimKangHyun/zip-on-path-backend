package egovframework.global.crawling.app;

import static egovframework.global.crawling.util.CrawlingSslUtil.*;

import egovframework.domain.announce.dao.AnnounceRepository;
import egovframework.global.crawling.dto.AnnounceCrawlResponse;
import egovframework.global.crawling.event.AnnounceCsvCreatedEvent;
import egovframework.global.crawling.util.CrawlingSource;
import egovframework.global.crawling.util.CrawlingStatus;
import egovframework.global.crawling.util.SaveDirUtil;
import egovframework.global.errorcode.CrawlingErrorCode;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ParserErrorCode;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LHCsvCrawlingServiceImpl implements CsvCrawlingService{

    private final AnnounceRepository announceRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Async("crawlingExecutor")
    @Scheduled(initialDelay = 0, fixedRate = 20_000)
    public void crawl() {

        AnnounceCrawlResponse response = crawlLastLH();

        if (!announceRepository.existsByCode(response.code())) {
            Path path = writeCsv(response);

            eventPublisher.publishEvent(
                new AnnounceCsvCreatedEvent(response.status(), response.source(), path)
            );
        }
    }

    @Override
    public Path writeCsv(AnnounceCrawlResponse response) {

        Path saveDir = SaveDirUtil.build("csv", response.source());
        Path csvFile = saveDir.resolve(response.code() + ".csv");

        try {
            if (!Files.exists(saveDir)) {
                Files.createDirectories(saveDir);
            }
            try (FileWriter writer = new FileWriter(csvFile.toFile(), true)) {
                writer.append(response.code().toString()).append(",");
                writer.append(response.title()).append(",");
                writer.append(response.startDate()).append(" ").append(response.startTime())
                    .append(",");
                writer.append(response.endDate()).append(" ").append(response.endTime())
                    .append("\n");
                writer.flush();
            }
            return csvFile;

        } catch (IOException e) {
            throw new CustomException(ParserErrorCode.PARSE_MISSING_DATA_ERROR);
        }
    }

    private AnnounceCrawlResponse crawlLastLH() {
        try {
            setupSSL();

            Document listDoc = Jsoup
                .connect("https://apply.lh.or.kr/lhapply/apply/wt/wrtanc/selectWrtancList.do?")
                .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                .data("mi", "1026")
                .data("srchUppAisTpCd", "061339")
                .data("uppAisTpCd", "13")
                .data("aisTpCd", "26")
                .data("cnpCd", "11")
                .data("panSs", "")
                .data("panNm", "청년 매입임대")
                .data("srchY", "Y")
                .data("schTy", "0")
                .data("currPage", "1")
                .data("listCo", "50")
                .userAgent("Mozilla/5.0")
                .timeout(10_000)
                .get();

            Element firstRow = listDoc.select(".bbs_ListA tbody tr").first();
            if (firstRow == null) {
                throw new CustomException(CrawlingErrorCode.CRAWLING_PARAMETER_INVALID);
            }

            Element linkBtn = firstRow.select("a.wrtancInfoBtn").first();
            String panId = Objects.requireNonNull(linkBtn).attr("data-id1");
            String title = firstRow.select("td.mVw.bbs_tit span").text();

            return crawlDetail(panId, title);

        } catch (Exception e) {
            throw new CustomException(CrawlingErrorCode.CRAWLING_SERVER_ERROR);
        }
    }

    private AnnounceCrawlResponse crawlDetail(String panId, String title) {
        try {
            setupSSL();

            Document detailDoc = Jsoup
                .connect("https://apply.lh.or.kr/lhapply/apply/wt/wrtanc/selectWrtancInfo.do")
                .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                .method(org.jsoup.Connection.Method.POST)
                .data("panId", panId)
                .data("ccrCnntSysDsCd", "03")
                .data("srchUppAisTpCd", "13")
                .data("uppAisTpCd", "13")
                .data("aisTpCd", "26")
                .data("srchAisTpCd", "26")
                .data("mi", "1026")
                .data("currPage", "1")
                .data("srchY", "N")
                .data("indVal", "N")
                .data("netbgn", "prwrt")
                .data("srchFilter", "N")
                .data("mvinQf", "0")
                .data("cnpCd", "11")
                .data("schTy", "1")
                .data("panNm", "청년 매입임대")
                .data("listCo", "50")
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .referrer("https://apply.lh.or.kr/lhapply/apply/wt/wrtanc/selectWrtancList.do")
                .timeout(15_000)
                .post();

            StringBuilder scripts = new StringBuilder();
            detailDoc.select("script").forEach(script -> {
                scripts.append(script.html()).append("\n");
            });

            String scriptContent = scripts.toString();

            String startDate = extractJsVar(scriptContent, "sbscAcpStDt");
            String startTime = extractJsVar(scriptContent, "sbscAcpStHm");
            String endDate = extractJsVar(scriptContent, "sbscAcpClsgDt");
            String endTime = extractJsVar(scriptContent, "sbscAcpClsgHm");

            if (startDate.isEmpty() || startTime.isEmpty() ||
                endDate.isEmpty() || endTime.isEmpty()) {
                throw new CustomException(ParserErrorCode.PARSE_MISSING_DATA_ERROR);
            }

            return new AnnounceCrawlResponse(
                Long.parseLong(panId),
                title,
                startDate,
                startTime,
                endDate,
                endTime,
                CrawlingSource.LH_CSV,
                CrawlingStatus.LH_CSV_SUCCESS
            );

        } catch (Exception e) {
            throw new CustomException(CrawlingErrorCode.CRAWLING_SERVER_ERROR);
        }
    }

    private String extractJsVar(String script, String varName) {
        Pattern pattern = Pattern.compile(
            "var\\s+" + Pattern.quote(varName) + "\\s*=\\s*['\"]([^'\"]*)['\"]"
        );

        Matcher matcher = pattern.matcher(script);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new CustomException(CrawlingErrorCode.CRAWLING_MISSING_DATA);
    }
}