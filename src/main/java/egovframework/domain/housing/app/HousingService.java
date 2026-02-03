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

            // 그 Type에 속한 상세 정보 중 가장 최신 것 조회 (혹은 전체 리스트)
//            defaultDetail = HousingDetailsResponse
//                                .from(housingDetailsRepository
//                                          .findTopByHousingTypeOrderByIdDesc(latestType)
//                                          .orElseThrow(() -> new CustomException(
//                                              HousingDetailsErrorCode.HOUSING_NOT_FOUND)));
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
            Housing housing = create(request, announce);
            housingRepository.save(housing);

            if ((i + 1) % batchSize == 0) {
                housingRepository.flush();
                entityManager.clear();
                log.debug("배치 flush 완료 - {} / {} 건", i + 1, requests.size());
            }
        }

        housingRepository.flush();
        entityManager.clear();

        log.info("배치 저장 완료 - 총 {} 건", requests.size());
    }
}