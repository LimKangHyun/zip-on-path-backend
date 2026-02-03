package egovframework.global.parser.service;

import egovframework.domain.announce.dao.AnnounceRepository;
import egovframework.domain.announce.entity.AnnounceOrg;
import egovframework.domain.announce.mapper.AnnounceMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class LHCsvImportServiceImpl extends AbstractCsvImportService {

    private final static String ANNOUNCE_TYPE = "매입 임대";

    public LHCsvImportServiceImpl(AnnounceRepository announceRepository,
        AnnounceMapper announceMapper,
        ApplicationEventPublisher eventPublisher) {
        super(announceRepository, announceMapper, eventPublisher);
    }

    @Override
    protected AnnounceOrg getAnnounceOrg() {
        return AnnounceOrg.LH;
    }

    @Override
    protected String getAnnounceType() {
        return ANNOUNCE_TYPE;
    }
}
