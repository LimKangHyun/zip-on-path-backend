package egovframework.global.parser.util;

import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ParserErrorCode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeParser {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");

    public static LocalDateTime parse(String dateTimeStr) {

        if (dateTimeStr == null || dateTimeStr.isBlank()) {
            throw new CustomException(ParserErrorCode.PARSE_INVALID_DATE_ERROR);
        }
        return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMAT);
    }
}