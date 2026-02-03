package egovframework.domain.announce.app;

import egovframework.domain.announce.dao.AnnounceRepository;
import egovframework.domain.announce.dto.AnnounceCreateRequest;
import egovframework.domain.announce.dto.AnnounceInfoResponse;
import egovframework.domain.announce.dto.AnnounceUpdateRequest;
import egovframework.domain.announce.entity.Announce;
import egovframework.domain.announce.entity.AnnounceOrg;
import egovframework.global.errorcode.AnnounceErrorCode;
import egovframework.global.errorcode.CustomException;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnnounceService {

    private final AnnounceRepository announceRepository;

    @Transactional(readOnly = true)
    public List<AnnounceInfoResponse> getAnnounceList() {
        return announceRepository
                   .findAll()
                   .stream()
                   .map(AnnounceInfoResponse::from)
                   .toList();
    }

    @Transactional
    public AnnounceInfoResponse updateAnnounce(AnnounceUpdateRequest request) {
        Announce announce = announceRepository
                                .findById(request.getId())
                                .orElseThrow(() -> new CustomException(
                                    AnnounceErrorCode.ANNOUNCE_NOT_FOUND));

        boolean isSameStartDate = Objects.equals(request.getStartDate(), announce.getStartDate());
        if (!isSameStartDate) {
            announce.changeStarDate(request.getStartDate());
        }
        boolean isSameEndDate = Objects.equals(request.getEndDate(), announce.getEndDate());
        if (!isSameEndDate) {
            announce.changeEndDate(request.getEndDate());
        }

        return AnnounceInfoResponse.from(announce);
    }

    @Transactional
    public AnnounceInfoResponse createAnnounce(AnnounceCreateRequest request) {
        Announce saved = announceRepository.save(
            new Announce(
                request.getCode(),
                request.getName(),
                request.getType(),
                AnnounceOrg.valueOf(request.getOrganization()),
                request.getStartDate(),
                request.getEndDate()
            )
        );
        return AnnounceInfoResponse.from(saved);
    }

    @Transactional
    public void deleteAnnounce(Long id) {
        Announce announce = announceRepository
                                .findById(id)
                                .orElseThrow(() -> new CustomException(
                                    AnnounceErrorCode.ANNOUNCE_NOT_FOUND));

        announceRepository.delete(announce);
    }
}
