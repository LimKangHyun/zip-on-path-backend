package egovframework.global.parser.listener;

import egovframework.global.crawling.event.CsvCreatedEvent;
import egovframework.global.parser.service.LHCsvImportServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class LHCsvToTableListener {

    private final LHCsvImportServiceImpl lhCsvToTableParser;

    @Transactional(rollbackFor = Exception.class)
    @EventListener(condition = "#event.source.name() == 'LH_CSV'")
    public void handle(CsvCreatedEvent event) {
        lhCsvToTableParser.parse(event.csvFilePath());

        log.info(event.crawlingStatus().getDescription());
    }

}