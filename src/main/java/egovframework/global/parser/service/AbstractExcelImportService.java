package egovframework.global.parser.service;

import com.fasterxml.jackson.databind.JsonNode;
import egovframework.domain.announce.entity.AnnounceOrg;
import egovframework.domain.housing.app.HousingService;
import egovframework.domain.housing.favorite.client.GeOnAddressClient;
import egovframework.global.errorcode.CrawlingErrorCode;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ParserErrorCode;
import egovframework.global.parser.dto.HousingExcelRequest;
import egovframework.global.parser.dto.RowData;
import egovframework.global.parser.mapper.PointMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public abstract class AbstractExcelImportService implements CrawlFileParser{

    protected static final int API_THREAD_POOL_SIZE = 10;
    protected static final int DEFAULT_BATCH_SIZE = 50;

    protected final GeOnAddressClient geOnAddressClient;
    protected final HousingService housingService;
    protected final PointMapper pointMapper;

    protected abstract AnnounceOrg getAnnounceOrg();

    protected abstract List<RowData> collectRowData(Sheet sheet);

    protected int getBatchSize() { return DEFAULT_BATCH_SIZE; }

    @Override
    public void parse(Path excelPath) {
        try (Workbook workbook = WorkbookFactory.create(excelPath.toFile())) {
            Sheet sheet = workbook.getSheetAt(0);
            List<RowData> rowDataList = collectRowData(sheet);
            Map<String, Point> points = convertAddressesBatch(rowDataList);
            List<HousingExcelRequest> requests = buildHousingRequests(rowDataList, points);
            saveHousingsBatch(requests);
        } catch (IOException e) {
            throw new CustomException(ParserErrorCode.EXCEL_IO_ERROR);
        }
    }

    protected Map<String, Point> convertAddressesBatch(List<RowData> rowDataList) {
        Map<String, Point> result = new ConcurrentHashMap<>();
        ExecutorService executor = Executors.newFixedThreadPool(API_THREAD_POOL_SIZE);

        List<String> uniqueAddresses = rowDataList.stream()
            .map(RowData::roadAddr)
            .distinct()
            .toList();

        List<CompletableFuture<Void>> futures = uniqueAddresses.stream()
            .map(addr -> CompletableFuture.runAsync(() -> {

                List<String> candidates = normalizeAddressCandidates(addr);
                Point point = null;

                for (String candidate : candidates) {
                    JsonNode jsonNode = null;
                    try {
                        jsonNode = geOnAddressClient.callInterApi(candidate);
                    } catch (IOException e) {
                        throw new CustomException(CrawlingErrorCode.CRAWLING_SERVER_ERROR);
                    }
                    JsonNode juso = jsonNode.path("result").path("jusoList").get(0);

                    point = pointMapper.toPoint(juso);
                    if (point != null) {
                        result.put(addr, point);
                        break;
                    }
                }
            }, executor))
            .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        executor.shutdown();
        return result;
    }

    protected List<HousingExcelRequest> buildHousingRequests(List<RowData> rowDataList, Map<String, Point> addressPointMap) {
        return rowDataList.stream().map(row -> {
            Point point = addressPointMap.get(row.roadAddr());
            if (point == null) {
                log.error("주소 좌표 변환 실패: {}", row);
                throw new CustomException(ParserErrorCode.PARSE_ADDRESS_POINT_ERROR);
            }

            return new HousingExcelRequest(
                row.housingName(),
                row.roadAddr(),
                point,
                row.roomNo(),
                row.personNumber(),
                row.exclusiveArea(),
                row.housingType(),
                row.commonArea(),
                row.roomCount(),
                row.floor(),
                row.hasElevator(),
                row.heatingType(),
                row.firstDeposit(), row.firstFee(),
                row.secondThirdDeposit(), row.secondThirdFee(),
                row.secondThirdDeposit(), row.secondThirdFee()
            );
        }).toList();
    }

    protected void saveHousingsBatch(List<HousingExcelRequest> requests) {
        housingService.saveHousingsBatch(requests, getAnnounceOrg(), getBatchSize());
    }

    protected List<String> normalizeAddressCandidates(String address) {
        if (address == null) return List.of();

        String base = address
            .split("[,(]")[0]
            .replaceAll("\\s+", " ")
            .trim();

        List<String> candidates = new ArrayList<>();
        candidates.add(base);

        int roIdx = base.lastIndexOf("로");
        if (roIdx != -1) {
            String roOnly = base.substring(0, roIdx + 1).trim();
            if (!roOnly.equals(base)) {
                candidates.add(roOnly);
            }
        }
        return candidates;
    }
}