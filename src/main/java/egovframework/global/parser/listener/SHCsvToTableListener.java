package egovframework.global.parser.listener;

import egovframework.global.crawling.event.CsvCreatedEvent;
import egovframework.global.parser.service.SHCsvImportServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class SHCsvToTableListener {

    private final SHCsvImportServiceImpl shCsvToTableParser;

    @Transactional(rollbackFor = Exception.class) //이건 뭔지
    @EventListener(condition = "#event.source.name() == 'SH_CSV'")
    public void handle(CsvCreatedEvent event) {
        shCsvToTableParser.parse(event.csvFilePath());

        log.info(event.crawlingStatus().getDescription());
    }
}