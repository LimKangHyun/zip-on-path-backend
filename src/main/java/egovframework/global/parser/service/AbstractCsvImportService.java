package egovframework.global.parser.service;

import static java.nio.file.Files.exists;
import static java.nio.file.Files.newBufferedReader;

import egovframework.domain.announce.dao.AnnounceRepository;
import egovframework.domain.announce.entity.Announce;
import egovframework.domain.announce.entity.AnnounceOrg;
import egovframework.domain.announce.mapper.AnnounceMapper;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ParserErrorCode;
import egovframework.global.parser.event.AnnounceDbSavedEvent;
import egovframework.global.parser.util.ParsingSource;
import egovframework.global.parser.util.ParsingStatus;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public abstract class AbstractCsvImportService implements CrawlFileParser {

    protected final AnnounceRepository announceRepository;
    protected final AnnounceMapper announceMapper;
    protected final ApplicationEventPublisher eventPublisher;

    protected abstract AnnounceOrg getAnnounceOrg();
    protected abstract String getAnnounceType();

    @Override
    public void parse(Path excelPath) {

        if (!exists(excelPath)) {
            throw new CustomException(ParserErrorCode.EXCEL_IO_ERROR);
        }

        try (BufferedReader reader = newBufferedReader(excelPath)) {
            String line;
            int lineNum = 0;

            while ((line = reader.readLine()) != null) {
                lineNum++;
                String[] parts = line.split(",");
                if (parts.length < 4) {
                    throw new CustomException(ParserErrorCode.PARSE_MISSING_DATA_ERROR);
                }

                Long code = Long.parseLong(parts[0].trim());
                String title = parts[1].trim();
                String[] start = parts[2].trim().split(" ");
                String[] end = parts[3].trim().split(" ");

                if (start.length != 2 || end.length != 2) {
                    throw new CustomException(ParserErrorCode.PARSE_DATE_FORMAT_ERROR);
                }

                if (!announceRepository.existsByCode(code)) {
                    Announce announce = announceMapper.toAnnounceEntity(
                        code, title, getAnnounceType(), getAnnounceOrg(),
                        start[0], start[1], end[0], end[1]
                    );
                    announceRepository.saveAndFlush(announce);

                    eventPublisher.publishEvent(new AnnounceDbSavedEvent(
                        ParsingSource.valueOf(getAnnounceOrg().name() + "_ANNOUNCE"),
                        ParsingStatus.valueOf(getAnnounceOrg().name() + "_ANNOUNCE_TABLE_SUCCESS"),
                        code
                    ));
                }
            }
        } catch (IOException e) {
            throw new CustomException(ParserErrorCode.PARSE_FILE_READ_ERROR);
        }
    }
}