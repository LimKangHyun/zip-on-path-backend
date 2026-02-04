package egovframework.global.parser.service;

import static egovframework.global.parser.util.CellValueReader.*;
import static egovframework.global.parser.util.CellValueReader.getDouble;
import static egovframework.global.parser.util.CellValueReader.getString;

import egovframework.domain.announce.entity.AnnounceOrg;
import egovframework.domain.housing.app.HousingService;
import egovframework.domain.housing.favorite.client.GeOnAddressClient;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ParserErrorCode;
import egovframework.global.parser.dto.RowData;
import egovframework.global.parser.dto.excel.LHExcelColumns;
import egovframework.global.parser.mapper.PointMapper;
import egovframework.global.parser.util.CellValueReader;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LHExcelImportServiceImpl extends AbstractExcelImportService {

    private static final int HEADER_ROW_INDEX = 7;
    private static final String HEATING_TYPE = null;

    public LHExcelImportServiceImpl(GeOnAddressClient geOnAddressClient,
        HousingService housingService,
        PointMapper pointMapper) {
        super(geOnAddressClient, housingService, pointMapper);
    }

    @Override
    protected AnnounceOrg getAnnounceOrg() {
        return AnnounceOrg.LH;
    }

    @Override
    protected List<RowData> collectRowData(Sheet sheet) {
        List<RowData> rowDataList = new ArrayList<>();

        for (int rowIdx = HEADER_ROW_INDEX + 1; rowIdx <= sheet.getLastRowNum(); rowIdx++) {
            Row row = sheet.getRow(rowIdx);

            rowDataList.add(parseRowData(row, rowIdx));
        }
        log.info("총 {}개 행 데이터 수집 완료", rowDataList.size());
        return rowDataList;
    }

    private RowData parseRowData(Row row, int rowIdx) {
        String housingName = getString(row.getCell(LHExcelColumns.HOUSING_NAME));
        String housingType = getString(row.getCell(LHExcelColumns.HOUSING_TYPE));
        String roadAddr = getString(row.getCell(LHExcelColumns.ROAD_ADDRESS));
        boolean hasElevator = getBooleanFromYN(row.getCell(LHExcelColumns.HAS_ELEVATOR));
        Integer personNumber = getPersonNumber(row.getCell(LHExcelColumns.PERSON_NUMBER));

        String floorStr = CellValueReader.getString(row.getCell(LHExcelColumns.FLOOR));
        Integer floor = Integer.parseInt(floorStr.replaceAll("\\D.*", ""));

        return new RowData(
            rowIdx,
            housingName,
            roadAddr,
            Math.toIntExact(getLong(row.getCell(LHExcelColumns.ROOM_NO))),
            personNumber,
            getDouble(row.getCell(LHExcelColumns.EXCLUSIVE_AREA)),
            getDouble(row.getCell(LHExcelColumns.COMMON_AREA)),
            Math.toIntExact(getLong(row.getCell(LHExcelColumns.ROOM_COUNT))),
            floor,
            hasElevator,
            HEATING_TYPE,
            housingType,
            getLong(row.getCell(LHExcelColumns.FIRST_DEPOSIT)),
            getLong(row.getCell(LHExcelColumns.FIRST_FEE)),
            getLong(row.getCell(LHExcelColumns.SECOND_THIRD_DEPOSIT)),
            getLong(row.getCell(LHExcelColumns.SECOND_THIRD_FEE))
        );
    }

    public boolean getBooleanFromYN(Cell cell) {
        String value = getString(cell);
        return "Y".equalsIgnoreCase(value);
    }

    public Integer getPersonNumber(Cell cell) {
        if (cell == null) {
            throw new CustomException(ParserErrorCode.PARSE_MISSING_DATA_ERROR);
        }
        String value = getString(cell);
        if (value == null || value.isEmpty()) {
            throw new CustomException(ParserErrorCode.PARSE_MISSING_DATA_ERROR);
        }
        String digits = value.replaceAll("[^0-9]", "");

        return digits.isEmpty() ? null : Integer.parseInt(digits);
    }
}