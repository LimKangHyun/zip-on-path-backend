package egovframework.global.parser.service;

import egovframework.domain.announce.dao.AnnounceRepository;
import egovframework.domain.announce.entity.AnnounceOrg;
import egovframework.domain.announce.mapper.AnnounceMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class SHCsvImportServiceImpl extends AbstractCsvImportService {

    private final static String ANNOUNCE_TYPE = "매입 임대";

    public SHCsvImportServiceImpl(AnnounceRepository announceRepository,
        AnnounceMapper announceMapper,
        ApplicationEventPublisher eventPublisher) {
        super(announceRepository, announceMapper, eventPublisher);
    }

    @Override
    protected AnnounceOrg getAnnounceOrg() {
        return AnnounceOrg.SH;
    }

    @Override
    protected String getAnnounceType() {
        return ANNOUNCE_TYPE;
    }
}