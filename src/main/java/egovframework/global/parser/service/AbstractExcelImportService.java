package egovframework.global.parser.service;

import com.fasterxml.jackson.databind.JsonNode;
import egovframework.domain.announce.entity.AnnounceOrg;
import egovframework.domain.housing.app.HousingService;
import egovframework.domain.housing.favorite.client.GeOnAddressClient;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ParserErrorCode;
import egovframework.global.parser.dto.HousingExcelRequest;
import egovframework.global.parser.dto.RowData;
import egovframework.global.parser.mapper.PointMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Component;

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
                try {
                    JsonNode jsonNode = geOnAddressClient.callRoad(addr);
                    JsonNode juso = jsonNode.path("result").path("jusoList").get(0);
                    Point point = pointMapper.toPoint(juso);
                    result.put(addr, point);
                } catch (Exception e) {
                    throw new CustomException(ParserErrorCode.PARSE_ADDRESS_POINT_ERROR);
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
}