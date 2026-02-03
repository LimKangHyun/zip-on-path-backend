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
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SHCsvCrawlingServiceImpl implements CsvCrawlingService {

    private final AnnounceRepository announceRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Async("crawlingExecutor")
    @Scheduled(initialDelay = 0, fixedRate = 20_000)
    public void crawl() {
        AnnounceCrawlResponse response = crawlLastSH();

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

            try (FileWriter writer = new FileWriter(csvFile.toFile(), false)) {
                writer.append(response.code().toString()).append(",");
                writer.append(response.title()).append(",");
                writer.append(response.startDate()).append(" ").append(response.startTime()).append(",");
                writer.append(response.endDate()).append(" ").append(response.endTime()).append("\n");
                writer.flush();
            }
            return csvFile;
        } catch (IOException e) {
            throw new CustomException(ParserErrorCode.CSV_WRITE_ERROR);
        }
    }

    private AnnounceCrawlResponse crawlLastSH() {
        try {
            setupSSL();

            Document listDoc = Jsoup
                .connect("https://www.i-sh.co.kr/main/lay2/program/S1T297C4476/www/brd/m_247/list.do")
                .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                .data("page", "1")
                .data("itm_seq_1", "1")
                .data("notType1", "2")
                .data("splyTy", "04")
                .data("annType1", "on")
                .data("srchTp", "0")
                .data("srchWord", "청년")
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .timeout(15_000)
                .get();

            Elements onclickLinks = listDoc.select("a[onclick*=getDetailView]");

            if (onclickLinks.isEmpty()) {
                throw new CustomException(CrawlingErrorCode.CRAWLING_PARAMETER_INVALID);
            }

            Element linkElement = onclickLinks.first();
            String title = Objects.requireNonNull(linkElement).text().trim();

            String onclick = linkElement.attr("onclick");

            Pattern seqPattern = Pattern.compile("getDetailView\\('(\\d+)'\\)");
            Matcher seqMatcher = seqPattern.matcher(onclick);

            if (!seqMatcher.find()) {
                throw new CustomException(CrawlingErrorCode.CRAWLING_MISSING_DATA);
            }

            String seq = seqMatcher.group(1);

            return crawlDetail(seq, title);
        } catch (Exception e) {
            throw new CustomException(CrawlingErrorCode.CRAWLING_SERVER_ERROR);
        }
    }

    private AnnounceCrawlResponse crawlDetail(String seq, String title) {
        try {
            setupSSL();
            Document doc = Jsoup.connect("https://www.i-sh.co.kr/main/lay2/program/S1T297C4476/www/brd/m_247/view.do")
                .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                .method(org.jsoup.Connection.Method.GET)
                .data("page", "1")
                .data("seq", seq)
                .data("itm_seq_1", "1")
                .data("multi_itm_seq", "2")
                .data("notType1", "2")
                .data("splyTy", "04")
                .data("annType1", "on")
                .data("srchTp", "0")
                .data("srchWord", "청년")
                .userAgent("Mozilla/5.0")
                .referrer("https://www.i-sh.co.kr/main/lay2/program/S1T297C4476/www/brd/m_247/list.do")
                .timeout(15_000)
                .get();

            String html = doc.html();
            String[] dateTime = extractStartEndDateTime(html);

            return new AnnounceCrawlResponse(
                Long.parseLong(seq),
                title,
                dateTime[0],
                dateTime[1],
                dateTime[2],
                dateTime[3],
                CrawlingSource.SH_CSV,
                CrawlingStatus.SH_CSV_SUCCESS
            );
        } catch (Exception e) {
            throw new CustomException(CrawlingErrorCode.CRAWLING_SERVER_ERROR);
        }
    }

    private String[] extractStartEndDateTime(String html) {
        List<Pattern> patterns = List.of(
            Pattern.compile("(\\d{4})\\.?(\\d{1,2})\\.?(\\d{1,2})\\.?\\([^)]+\\)\\s*(\\d{1,2}:\\d{2})\\s*~\\s*(\\d{1,2})\\.?(\\d{1,2})\\.?\\([^)]+\\)\\s*(\\d{1,2}:\\d{2})"),
            Pattern.compile("청약신청[^:]*:\\s*(\\d{4})[.\\s]+(\\d{1,2})[.\\s]+(\\d{1,2})[^\\d]+(\\d{1,2}:\\d{2})[^~]*~[^\\d]*(\\d{1,2})[.\\s]+(\\d{1,2})[^\\d]+(\\d{1,2}:\\d{2})")
        );

        for (Pattern p : patterns) {
            Matcher m = p.matcher(html);
            if (m.find()) {
                String startDate = String.format("%s.%02d.%02d", m.group(1), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
                String startTime = m.group(4);
                String endDate = String.format("%s.%02d.%02d", m.group(1), Integer.parseInt(m.group(5)), Integer.parseInt(m.group(6)));
                String endTime = m.group(7);
                return new String[]{startDate, startTime, endDate, endTime};
            }
        }
        throw new CustomException(ParserErrorCode.PARSE_MISSING_DATA_ERROR);
    }
}