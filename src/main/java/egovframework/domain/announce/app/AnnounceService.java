package egovframework.domain.announce.app;

import egovframework.domain.announce.dao.AnnounceRepository;
import egovframework.domain.announce.dto.AnnounceCreateRequest;
import egovframework.domain.announce.dto.AnnounceUpdateRequest;
import egovframework.domain.announce.entity.Announce;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnounceService {

    private final AnnounceRepository announceRepository;

    @Transactional
    public List<Announce> getAnnounceList() {
        return announceRepository.findAll();
    }

    @Transactional
    public void updateAnnounce(AnnounceUpdateRequest request) {
        Announce announce = announceRepository
            .findById(request.getId())
            .orElseThrow(() -> new IllegalArgumentException("해당 공고가 없음"));

        announce.changeName(request.getName());
        announce.changeType(request.getType());
        announce.changeOrganization(request.getOrganization());
        announce.changeStarDate(request.getStartDate());
        announce.changeEndDate(request.getEndDate());
    }

    @Transactional
    public void createAnnounce(AnnounceCreateRequest request) {
        announceRepository.save(new Announce(request.getName(), request.getType(), request.getOrganization(), request.getStartDate(), request.getEndDate()));
    }

    @Transactional
    public void deleteAnnounce(int announceId) {
        Announce announce = announceRepository
            .findById(announceId)
            .orElseThrow(() -> new IllegalArgumentException("해당 공고 없음"));
    }
}
