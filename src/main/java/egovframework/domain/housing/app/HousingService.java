package egovframework.domain.housing.app;

import static egovframework.domain.housing.entity.Housing.create;

import egovframework.domain.announce.dao.AnnounceRepository;
import egovframework.domain.announce.entity.Announce;
import egovframework.domain.announce.entity.AnnounceOrg;
import egovframework.domain.housing.api.FacilityFilterRequest;
import egovframework.domain.housing.api.FeatureCollectionResponse;
import egovframework.domain.housing.api.HousingAddrResponse;
import egovframework.domain.housing.api.HousingInfoResponse;
import egovframework.domain.housing.api.HousingInitResponse;
import egovframework.domain.housing.api.HousingUpdateRequest;
import egovframework.domain.housing.api.PointGeometryResponse;
import egovframework.domain.housing.dao.HousingRepository;
import egovframework.domain.housing.entity.Housing;
import egovframework.domain.housingDetails.api.HousingDetailsResponse;
import egovframework.domain.housingDetails.dao.HousingDetailsRepository;
import egovframework.domain.housingDetails.entity.HousingDetails;
import egovframework.domain.housingType.api.HousingTypeSummaryResponse;
import egovframework.domain.housingType.dao.HousingTypeRepository;
import egovframework.domain.housingType.entity.HousingType;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.HousingErrorCode;
import egovframework.global.parser.dto.HousingExcelRequest;
import jakarta.persistence.EntityManager;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class HousingService {

    private final AnnounceRepository announceRepository;
    private final HousingRepository housingRepository;
    private final HousingTypeRepository housingTypeRepository;
    private final HousingDetailsRepository housingDetailsRepository;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public FeatureCollectionResponse getFeatureCollection() {
        List<PointGeometryResponse> pointGeometryResponseList = housingRepository
            .findAll()
            .stream()
            .map(
                housing -> PointGeometryResponse.from(
                    housing))
            .toList();
        return FeatureCollectionResponse.of(pointGeometryResponseList, "임대 주택 포인트 레이어");
    }

    @Transactional(readOnly = true)
    public List<HousingAddrResponse> getHousingLocationList() {
        return housingRepository
                   .findAll()
                   .stream()
                   .map(housing -> HousingAddrResponse.from(housing))
                   .toList();
    }

    @Transactional(readOnly = true)
    public HousingInfoResponse getHousingInfo(Long id) {
        Housing housing = housingRepository
                              .findById(id)
                              .orElseThrow(
                                  () -> new CustomException(HousingErrorCode.HOUSING_NOT_FOUND));
        return HousingInfoResponse.from(housing);
    }

    @Transactional
    public FeatureCollectionResponse getFacilityFilterHousing(
        FacilityFilterRequest facilityFilterRequest) {

        List<String> categories = facilityFilterRequest.getFacilityCategory();
        List<Housing> housings = housingRepository
                                     .findByRoadAddrContaining(
                                         facilityFilterRequest.getDistrict());

        List<PointGeometryResponse> features =
            housings.stream()
                .filter(house -> {
                    int FacilityNumInHousingBuffer =
                        housingRepository.existsByFacilityFilter( // 공간분석에 필요한 메서드
                            house.getPointX(),
                            house.getPointY(),
                            categories,
                            facilityFilterRequest.getRadius()
                        );
                    return FacilityNumInHousingBuffer == categories.size();

                })
                .map(house -> PointGeometryResponse.from(house))
                .toList();
        return FeatureCollectionResponse.of(features, "편의시설 필터링된 주택 레이어");
    }

    @Transactional
    public HousingInfoResponse updateHouseInfo(HousingUpdateRequest housingUpdateRequest) {
        Housing housing = housingRepository
                              .findById(housingUpdateRequest.getId())
                              .orElseThrow(
                                  () -> new CustomException(HousingErrorCode.HOUSING_NOT_FOUND));
        return HousingInfoResponse.from(housing.updateHousing(housingUpdateRequest));
    }

    public void deleteHousing(Long id) {
        Housing deletedHousing = housingRepository
            .findById(id)
            .orElseThrow(
                () -> new CustomException(
                    HousingErrorCode.HOUSING_NOT_FOUND));
        housingRepository.delete(deletedHousing);
    }

    @Transactional(readOnly = true)
    public HousingInitResponse getHousingInitInfo(Long housingId) {
        Housing housing = housingRepository.findById(housingId)
                              .orElseThrow(() -> new IllegalArgumentException("없는 건물입니다"));
        List<HousingType> types = housingTypeRepository.findAllByHousingIdOrderByIdDesc(housingId);
        List<HousingTypeSummaryResponse> housingTypeSummaryResponseList = types.stream()
            .map(
                housingType -> HousingTypeSummaryResponse.from(
                    housingType))
            .toList();
        List<HousingDetailsResponse> defaultDetailList = null;
        if (!types.isEmpty()) {

            HousingType latestType = types.get(0);
            defaultDetailList = housingDetailsRepository.findByHousingType(latestType)
                                    .stream()
                                    .map((housingDetails) -> HousingDetailsResponse.from(housingDetails))
                                    .toList();
        }
        return new HousingInitResponse
                   (housing, housingTypeSummaryResponseList, defaultDetailList);
    }

    @Transactional
    public void saveHousingsBatch(List<HousingExcelRequest> requests, AnnounceOrg org, int batchSize) {

        Announce announce = announceRepository.findTop1ByOrganizationOrderByIdDesc(org);

        for (int i = 0; i < requests.size(); i++) {
            HousingExcelRequest request = requests.get(i);

            Housing housing = housingRepository.findByRoadAddr(request.roadAddr())
                .orElseGet(() -> {
                    Housing h = Housing.create(request, announce); // Housing + Type + Details 생성
                    housingRepository.save(h);
                    return h;
                });

            // Housing이 이미 존재하면 HousingType부터 새로 만들고 HousingDetails 연결
            boolean typeExists = housing.getHousingTypes().stream()
                .anyMatch(ht -> ht.getHousingType().equals(request.housingType()));

            HousingType housingType;
            if (typeExists) {
                housingType = housing.getHousingTypes().stream()
                    .filter(ht -> ht.getHousingType().equals(request.housingType()))
                    .findFirst()
                    .get();
            } else {
                housingType = HousingType.create(request, housing);
                housing.addType(housingType);
            }

            // HousingType 내에서도 HousingDetails 체크 후 추가
            boolean detailsExists = housingType.getHousingDetails().stream()
                .anyMatch(hd -> hd.getRoomNo().equals(request.roomNo())); // 필요하면 더 상세 체크
            if (!detailsExists) {
                HousingDetails details = HousingDetails.create(request, housingType);
                housingType.addDetail(details);
            }

            if ((i + 1) % batchSize == 0) {
                housingRepository.flush();
                entityManager.clear();
                log.debug("배치 flush 완료 - {} / {} 건", i + 1, requests.size());
            }
        }
        housingRepository.flush();
        entityManager.clear();
        log.info("배치 저장 완료 - 총 {} 건", requests.size());

        housingRepository.flush();
        entityManager.clear();

        log.info("배치 저장 완료 - 총 {} 건", requests.size());
    }

    public boolean existsByRoadAddr(String roadAddr) {
        return housingRepository.existsByRoadAddr(roadAddr);
    }
}