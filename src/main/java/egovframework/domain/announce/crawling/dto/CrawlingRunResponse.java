package egovframework.domain.announce.crawling.dto;

import egovframework.domain.announce.crawling.util.CrawlingStatus;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CrawlingRunResponse {

    private int total;
    private int success;
    private int fail;
    private List<Item> items;

    @Getter
    @AllArgsConstructor
    public static class Item {
        private String source;
        private String fileName;
        private CrawlingStatus status;
    }

}
