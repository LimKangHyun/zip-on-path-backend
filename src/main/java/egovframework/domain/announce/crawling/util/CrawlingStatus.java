package egovframework.domain.announce.crawling.util;

public enum CrawlingStatus {
    SUCCESS("성공"),
    FAIL("실패"),
    DUPLICATE("중복");

    private final String description;

    CrawlingStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
