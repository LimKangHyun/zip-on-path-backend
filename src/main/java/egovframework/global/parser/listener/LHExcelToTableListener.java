package egovframework.global.parser.listener;

import egovframework.global.crawling.event.ExcelCreatedEvent;
import egovframework.global.crawling.util.CrawlingStatus;
import egovframework.global.parser.service.LHExcelImportServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class LHExcelToTableListener {

    private final LHExcelImportServiceImpl lhExcelImportServiceImpl;

    @Async("parsingExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @EventListener(condition = "#event.source.name() == 'LH_EXCEL'")
    public void handle(ExcelCreatedEvent event) {
        lhExcelImportServiceImpl.parse(event.excelPath());

        log.info(CrawlingStatus.LH_EXCEL_SUCCESS.name());
    }
}
