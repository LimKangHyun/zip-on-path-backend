package egovframework.domain.housingDetails.app;

import egovframework.domain.housing.api.HousingFullInformationResponse;
import egovframework.domain.housingDetails.api.HousingDetailsListResponse;
import egovframework.domain.housingDetails.api.HousingDetailsResponse;
import egovframework.domain.housingDetails.api.HousingDetailsUpdateRequest;
import egovframework.domain.housingDetails.api.HousingDetailsUpdateResponse;
import egovframework.domain.housingDetails.dao.HousingDetailsRepository;
import egovframework.domain.housingDetails.entity.HousingDetails;
import egovframework.domain.housingType.dao.HousingTypeRepository;
import egovframework.domain.housingType.entity.HousingType;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.HousingDetailsErrorCode;
import egovframework.global.errorcode.HousingTypeErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class HousingDetailsService {

    private final HousingDetailsRepository housingDetailsRepository;
    private final HousingTypeRepository housingTypeRepository;

    @Transactional(readOnly = true)
    public HousingDetailsResponse getHousingDetails(Long id) {
        HousingDetails housingDetails = housingDetailsRepository
                                            .findById(id)
                                            .orElseThrow(() -> {
                                                return new CustomException(
                                                    HousingDetailsErrorCode.HOUSING_NOT_FOUND);
                                            });
        return HousingDetailsResponse.from(housingDetails);
    }

    @Transactional(readOnly = true)
    public HousingDetailsListResponse getHousingDetailsList() {
        List<HousingDetailsResponse> housingDetailsList = housingDetailsRepository
                                                              .findAll()
                                                              .stream()
                                                              .map(
                                                                  housingDetails -> HousingDetailsResponse.from(
                                                                      housingDetails))
                                                              .toList();
        return HousingDetailsListResponse.from(housingDetailsList);
    }

    public HousingDetailsUpdateResponse updateHousingDetails(Long id,
        HousingDetailsUpdateRequest housingDetailsUpdateRequest) {
        HousingDetails housingDetails = housingDetailsRepository.findById(id).orElseThrow(() -> {
            throw new CustomException(HousingDetailsErrorCode.HOUSING_NOT_FOUND);
        });
        housingDetails.update(housingDetailsUpdateRequest);
        if (housingDetailsUpdateRequest.getHousingTypeId() != null) {
            HousingType updateHousingType =
                    housingTypeRepository.findById(
                                    housingDetailsUpdateRequest.getHousingTypeId()
                            )
                            .orElseThrow(() ->
                                    new CustomException(
                                            HousingTypeErrorCode.HOUSING_TYPE_NOT_FOUND
                                    )
                            );
            housingDetails.changeHousingType(updateHousingType);
        }
        return HousingDetailsUpdateResponse.from(housingDetails);
    }


    public void deleteHousingDetails(Long id) {
        HousingDetails deleteHousingDetails = housingDetailsRepository.findById(id)
                                                  .orElseThrow(() -> new CustomException(
                                                      HousingDetailsErrorCode.HOUSING_NOT_FOUND));
        housingDetailsRepository.delete(deleteHousingDetails);
    }


    @Transactional(readOnly = true)
    public HousingDetailsListResponse getHousingDetailsByHousingType(Long housingTypeId) {
        HousingType housingType = housingTypeRepository.findById(housingTypeId)
                                      .orElseThrow(()-> new CustomException(HousingTypeErrorCode.HOUSING_TYPE_NOT_FOUND));

        return HousingDetailsListResponse.from(housingDetailsRepository.findByHousingType(housingType)
                                                   .stream()
                                                   .map(housingDetails -> HousingDetailsResponse.from(housingDetails))
                                                   .toList());
    }
}
