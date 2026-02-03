package egovframework.global.parser.util;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;

public final class CellValueReader {

    private CellValueReader() {}

    public static Long getLong(Cell cell) {
        if (cell == null) return null;

        return switch (cell.getCellType()) {
            case NUMERIC -> (long) cell.getNumericCellValue();
            case STRING -> {
                String value = cell.getStringCellValue().replaceAll(",", "").trim();
                yield value.isEmpty() ? null : Long.parseLong(value);
            }
            default -> null; // NotNull 적용하기
        };
    }

    public static Double getDouble(Cell cell) {
        if (cell == null) return null;

        return switch (cell.getCellType()) {
            case NUMERIC -> cell.getNumericCellValue();
            case STRING -> {
                String value = cell.getStringCellValue()
                    .replaceAll(",", "")
                    .trim();

                yield value.isEmpty() ? null : Double.parseDouble(value);
            }
            default -> null;
        };
    }

    public static String getString(Cell cell) {
        if (cell == null) return null;

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue().toLocalDate().toString();
                }
                yield String.valueOf((long) cell.getNumericCellValue());
            }
            case FORMULA -> cell.getCellFormula();
            default -> null;
        };
    }
}