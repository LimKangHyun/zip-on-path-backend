package egovframework.domain.housing.app;

import egovframework.domain.housing.api.FeatureCollectionResponse;
import egovframework.domain.housing.api.HousingAddrResponse;
import egovframework.domain.housing.api.HousingInfoResponse;
import egovframework.domain.housing.api.HousingUpdateRequest;
import egovframework.domain.housing.api.PointGeometryResponse;
import egovframework.domain.housing.dao.HousingRepository;
import egovframework.domain.housing.entity.Housing;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.HousingErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HousingService {

    private final HousingRepository housingRepository;

    @Transactional(readOnly = true)
    public FeatureCollectionResponse getFeatureCollection(){
        List<PointGeometryResponse> pointGeometryResponseList =  housingRepository
                   .findAll()
                   .stream()
                   .map(housing -> PointGeometryResponse.from(housing))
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
    public HousingInfoResponse getHousingInfo(Integer id) {
        Housing housing = housingRepository
                              .findById(id)
                              .orElseThrow(
                                  () -> new CustomException(HousingErrorCode.HOUSING_NOT_FOUND));
        return HousingInfoResponse.from(housing);
    }

    @Transactional
    public HousingInfoResponse updateHouseInfo(HousingUpdateRequest housingUpdateRequest) {
        Housing housing = housingRepository
                              .findById(housingUpdateRequest.getId())
                              .orElseThrow(
                                  () -> new CustomException(HousingErrorCode.HOUSING_NOT_FOUND));
        return HousingInfoResponse.from(housing.updateHousing(housingUpdateRequest));
    }

    @Transactional
    public void deleteHousing(Integer id) {
        Housing deletedHousing = housingRepository
                                     .findById(id)
                                     .orElseThrow(
                                         () -> new CustomException(
                                             HousingErrorCode.HOUSING_NOT_FOUND));

        housingRepository.delete(deletedHousing);
    }
}
