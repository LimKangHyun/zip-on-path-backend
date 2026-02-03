package egovframework.global.crawling.util;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class SaveDirUtil {

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.BASIC_ISO_DATE;

    private SaveDirUtil() {}

    public static Path build(
        String fileType,
        CrawlingSource source
    ) {
        String date = LocalDate.now().format(FORMATTER);

        return Path.of(
            fileType,
            source.name().toLowerCase(),
            date
        );
    }
}