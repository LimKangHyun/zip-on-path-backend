package egovframework.global.crawling.listener;

import egovframework.global.crawling.app.LHExcelCrawlingServiceImpl;
import egovframework.global.parser.event.AnnounceDbSavedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class LHExcelCrawlingListener {

    private final LHExcelCrawlingServiceImpl lhExcelCrawlingServiceImpl;

    @Async("parsingExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT,
        condition = "#event.source.name() == 'LH_ANNOUNCE'")
    public void handle(AnnounceDbSavedEvent event) {
        lhExcelCrawlingServiceImpl.crawl(event.announceCode());

        log.info(event.parsingStatus().getDescription());
    }

}
