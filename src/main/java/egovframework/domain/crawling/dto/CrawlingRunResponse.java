package egovframework.domain.crawling.dto;

import egovframework.domain.announce.entity.Announce;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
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
        private String status;
    }

}
