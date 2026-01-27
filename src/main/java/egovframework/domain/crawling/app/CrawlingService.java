package egovframework.domain.crawling.app;

import egovframework.domain.crawling.dto.CrawlingRunResponse;
import egovframework.domain.crawling.dto.CrawlingRunResponse.Item;
import egovframework.domain.crawling.type.CrawlingSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import lombok.RequiredArgsConstructor;
import org.jsoup.Connection.Method;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CrawlingService {

//  @Scheduled(fixedRate = 60 * 60 * 12)
//  @Scheduled(fixedRate = 10)
    @Transactional
    public CrawlingRunResponse run() {

        List<Item> items = new ArrayList<>();

        try {
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, new TrustManager[]{new X509TrustManager() {
                public void checkClientTrusted(X509Certificate[] chain, String authType) {
                }

                public void checkServerTrusted(X509Certificate[] chain, String authType) {
                }

                public X509Certificate[] getAcceptedIssuers() {
                    return null;
                }
            }}, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            throw new RuntimeException(e);
        }

        for (CrawlingSource src : CrawlingSource.values()) {
            items.addAll(runSource(src));
        }

        int total = items.size();
        int success = (int) items.stream().filter(i -> "SUCCESS".equals(i.getStatus())).count();
        int fail = total - success;

        return new CrawlingRunResponse(total, success, fail, items);
    }

    private List<Item> runSource(CrawlingSource source) {
        Path saveDir = buildSaveDir(source.name());

        try {
            Files.createDirectories(saveDir);

            return switch (source) {
                case LH -> crawlLH(saveDir);
                case SH -> crawlSH(saveDir);
            };

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private List<Item> crawlLH(Path saveDir) {
        String fileName = "";
        String status = "FAIL";
        try {
            // DOM 형식 문서를 담은 Document 클래스의 객체 doc
            Document doc =
                Jsoup
                    .connect("https://apply.lh.or.kr/lhapply/apply/wt/wrtanc/selectWrtancList.do?")
                    .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                    .data("mi", "1026")
                    .data("srchUppAisTpCd", "061339") // 상위 유형 검색 코드
                    .data("uppAisTpCd", "13")         // 실제 선택된 유형 (매입임대)
                    .data("aisTpCd", "26")            // 세부 유형 (매입임대)
                    .data("cnpCd", "11")              // 서울
                    .data("panSs", "")                // 상태 (전체면 비움)
                    .data("panNm", "청년 매입임대")      // 검색어
                    .data("srchY", "Y")               // ★ 검색 여부를 Y로 해줘야 필터가 먹힙니다
                    .data("schTy", "0")               // 게시일 기준
                    .data("startDt", "2025-10-14")
                    .data("endDt", "2026-01-27")
                    .data("currPage", "1")
                    .data("listCo", "50")             // 한 번에 볼 개수
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            // 2. 목록에서 가장 첫 번째(최상단) 행(tr) 딱 하나만 선택
            //Element firstRow = listDoc.select(".bbs_ListA tbody tr").first();
            Element firstRow = doc.select(".bbs_ListA tbody tr").first();

            // 3. 최상단 공고의 상세 페이지 진입을 위한 파라미터 추출
            Element linkBtn = firstRow.select("a.wrtancInfoBtn").first();
            String panId = linkBtn.attr("data-id1"); // 비교
            String title = linkBtn.select("span").first().text();

            // 4. 상세 페이지로 "클릭해서 들어가기" (두 번째 Request)
            Document detailDoc =
                Jsoup
                    .connect("https://apply.lh.or.kr/lhapply/apply/wt/wrtanc/selectWrtancInfo.do")
                    .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                    .data("panId", panId)
                    .data("ccrCnntSysDsCd", "03")
                    .data("uppAisTpCd", "13")
                    .data("aisTpCd", "26")
                    .data("mi", "1026")
                    .data("netbgn", "prwrt")
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            // 5. 상세페이지에서
            Element excelLink = detailDoc.select("a:contains(.xlsx)").first();

            if (excelLink != null) {
                String href = excelLink.attr("href");
                String fileId = href.split("'")[1];

                fileName = excelLink.text().trim();
                String downloadUrl = "https://apply.lh.or.kr/lhapply/lhFile.do?fileid=" + fileId;

                Path targetPath = saveDir.resolve(fileName);

                byte[] fileBytes = Jsoup.connect(downloadUrl)
                                       .sslSocketFactory(
                                           HttpsURLConnection.getDefaultSSLSocketFactory())
                                       .ignoreContentType(true)        // 엑셀 파일이라도 무시하고 받아옴
                                       .maxBodySize(0)                 // 용량 제한 해제 (중요!)
                                       .execute()
                                       .bodyAsBytes();

                Files.write(targetPath, fileBytes);
            }

            status = "SUCCESS";

        } catch (Exception e) {
            e.printStackTrace();
        }

        return List.of(new Item(
            "LH",
            fileName,
            status
        ));
    }

    private List<Item> crawlSH(Path saveDir) {
        String fileName = "";
        String status = "FAIL";
        try {
            Document doc =
                Jsoup
                    .connect(
                        "https://www.i-sh.co.kr/main/lay2/program/S1T297C4476/www/brd/m_247/list.do")
                    .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                    .data("page", "1")
                    .data("itm_seq_1", "1")
                    .data("multi_itm_seq", "") // 필요시 값 할당
                    .data("isRecrnoti", "notType1")
                    .data("splyTy", "04")      // 매입임대
                    .data("annType1", "on")
                    .data("srchTp", "0")
                    .data("srchWord", "청년")   // 검색어 '청년'
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            Element firstRow = doc.select("#listTb table tbody tr").first();

            if (firstRow == null) {
                System.out.println("1");
                return List.of(new Item("SH", fileName, status));
            }

            Element linkBtn = firstRow.select("td.txtL a").first();
            String title = linkBtn.text().trim();
            String onClickVal = linkBtn.attr("onclick");

            String seqId = onClickVal.split("'")[1];

            Document detailDoc =
                Jsoup
                    .connect(
                        "https://www.i-sh.co.kr/main/lay2/program/S1T297C4476/www/brd/m_247/view.do")
                    .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                    .data("seq", seqId)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            Element txtLink = detailDoc.select("a:contains(.txt)").first();
            if (txtLink == null) {
                System.out.println("2");
                return List.of(new Item("SH", fileName, status));
            }

            String txtContent = Jsoup.connect("https://www.i-sh.co.kr/main/com/file/innoFD.do")
                                    .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                                    .data("brdId", "GS0401")
                                    .data("seq", seqId)
                                    .data("fileTp", "A")
                                    .data("fileSeq", "18") // 고정값 혹은 추출 필요
                                    .timeout(10000)
                                    .ignoreContentType(true).execute().body(); // 메모장에서 String 주소 가져오기


            String lid = txtContent.split("lid=")[1].split("\\s+")[0].trim();
            if (lid.isEmpty()) {
                System.out.println("3");
                return List.of(new Item("SH", fileName, status));
            }
            System.out.println(lid);

            fileName = title.replaceAll("[\\\\/:*?\"<>|]", "_") + ".xlsx";

            byte[] fileBytes =
                Jsoup
                    .connect("https://webhard.i-sh.co.kr/pm/linkdown.htm")
                    .sslSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory())
                    .header("Referer", "https://www.i-sh.co.kr/")
                    .data("lid", lid)
                    .data("act", "down")
                    .data("linkpwd", "")
                    .timeout(10000)
                    .method(Method.POST)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/144.0.0.0 Safari/537.36")
                    .ignoreContentType(true)        // 엑셀 파일이라도 무시하고 받아옴
                    .maxBodySize(0)                 // 용량 제한 해제 (중요!)
                    .execute()
                    .bodyAsBytes();

            Files.write(saveDir.resolve(fileName), fileBytes);
            status = "SUCCESS";

        } catch (Exception e) {
            e.printStackTrace();
        }

        return List.of(new Item(
            "SH",
            fileName,
            status
        ));
    }


    private Path buildSaveDir(String src) {
        LocalDate nowDate = LocalDate.now();
        return Path.of(
            "excel",
            src.toLowerCase(),
            String.valueOf(nowDate.getYear()),
            String.valueOf(nowDate.getMonthValue()),
            String.valueOf(nowDate.getDayOfMonth())
        );
    }

}
