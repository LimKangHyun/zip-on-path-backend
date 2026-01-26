package egovframework.domain.housing.app;

import egovframework.domain.housing.api.HousingAddrDto;
import egovframework.domain.housing.api.HousingInfoDto;
import egovframework.domain.housing.api.HousingUpdateDto;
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
    public List<HousingAddrDto> getHousingLocationList() {
        return housingRepository
                   .findAll()
                   .stream()
                   .map(housing -> HousingAddrDto.from(housing))
                   .toList();
    }

    @Transactional(readOnly = true)
    public HousingInfoDto getHousingInfo(Integer id) {
        Housing housing = housingRepository
                              .findById(id)
                              .orElseThrow(
                                  () -> new CustomException(HousingErrorCode.HOUSING_NOT_FOUND));
        return HousingInfoDto.from(housing);
    }

    @Transactional
    public HousingInfoDto updateHouseInfo(HousingUpdateDto housingUpdateDto) {
        Housing housing = housingRepository
                              .findById(housingUpdateDto.getId())
                              .orElseThrow(
                                  () -> new CustomException(HousingErrorCode.HOUSING_NOT_FOUND));
        return HousingInfoDto.from(housing.updateHousing(housingUpdateDto));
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
