package egovframework.global.parser.event;

import egovframework.global.parser.util.ParsingSource;
import egovframework.global.parser.util.ParsingStatus;

public record AnnounceDbSavedEvent(
    ParsingSource source,
    ParsingStatus parsingStatus,
    Long announceCode
) {}
