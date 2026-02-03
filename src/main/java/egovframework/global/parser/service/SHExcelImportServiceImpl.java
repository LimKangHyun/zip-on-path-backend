package egovframework.global.parser.service;

import static egovframework.global.parser.util.CellValueReader.*;

import egovframework.domain.announce.entity.AnnounceOrg;
import egovframework.domain.housing.app.HousingService;
import egovframework.domain.housing.favorite.client.GeOnAddressClient;
import egovframework.global.parser.dto.RowData;
import egovframework.global.parser.dto.excel.SHExcelColumns;
import egovframework.global.parser.mapper.PointMapper;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SHExcelImportServiceImpl extends AbstractExcelImportService {

    private static final int HEADER_ROW_INDEX = 5;
    private static final String ANNOUNCE_TYPE = "매입 임대";
    private static final Integer PERSON_NUMBER = null;
    private static final Double COMMON_AREA = null;
    private static final Integer ROOM_COUNT = null;
    private static final Integer FLOOR = null;
    private static final Boolean HAS_ELEVATOR = null;
    private static final String HEATING_TYPE = null;

    public SHExcelImportServiceImpl(GeOnAddressClient geOnAddressClient,
        HousingService housingService,
        PointMapper pointMapper) {
        super(geOnAddressClient, housingService, pointMapper);
    }

    @Override
    protected AnnounceOrg getAnnounceOrg() {
        return AnnounceOrg.SH;
    }

    @Override
    protected List<RowData> collectRowData(Sheet sheet) {
        List<RowData> rowDataList = new ArrayList<>();

        for (int rowIdx = HEADER_ROW_INDEX + 1; rowIdx <= sheet.getLastRowNum(); rowIdx++) {
            Row row = sheet.getRow(rowIdx);

            rowDataList.add(new RowData(
                rowIdx,
                getString(row.getCell(SHExcelColumns.HOUSING_NAME)),
                getString(row.getCell(SHExcelColumns.ROAD_ADDRESS)),
                Math.toIntExact(getLong(row.getCell(SHExcelColumns.ROOM_NO))),
                PERSON_NUMBER,
                getDouble(row.getCell(SHExcelColumns.EXCLUSIVE_AREA)),
                COMMON_AREA,
                ROOM_COUNT,
                FLOOR,
                HAS_ELEVATOR,
                HEATING_TYPE,
                getString(row.getCell(SHExcelColumns.HOUSING_TYPE)),
                getLong(row.getCell(SHExcelColumns.FIRST_DEPOSIT)),
                getLong(row.getCell(SHExcelColumns.FIRST_FEE)),
                getLong(row.getCell(SHExcelColumns.SECOND_THIRD_DEPOSIT)),
                getLong(row.getCell(SHExcelColumns.SECOND_THIRD_FEE))
            ));
        }
        return rowDataList;
    }
}