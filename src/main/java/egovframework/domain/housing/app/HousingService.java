package egovframework.domain.housing.app;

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
import egovframework.global.errorcode.HousingDetailsErrorCode;
import egovframework.global.errorcode.HousingErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class HousingService {

    private final HousingRepository housingRepository;
    private final HousingTypeRepository housingTypeRepository;
    private final HousingDetailsRepository housingDetailsRepository;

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
        HousingDetailsResponse defaultDetail = null;
        if (!types.isEmpty()) {
            // 가장 최신 Type (리스트의 0번째가 ID가 제일 높음)
            HousingType latestType = types.get(0);

            // 그 Type에 속한 상세 정보 중 가장 최신 것 조회 (혹은 전체 리스트)
            defaultDetail = HousingDetailsResponse
                                .from(housingDetailsRepository
                                          .findTopByHousingTypeOrderByIdDesc(latestType)
                                          .orElseThrow(() -> new CustomException(
                                              HousingDetailsErrorCode.HOUSING_NOT_FOUND)));
        }
        return new HousingInitResponse
                   (housing, housingTypeSummaryResponseList, defaultDetail);
    }
}
