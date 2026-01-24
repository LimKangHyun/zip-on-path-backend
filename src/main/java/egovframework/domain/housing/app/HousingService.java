package egovframework.domain.housing.app;

import egovframework.domain.housing.api.HousingAddrDto;
import egovframework.domain.housing.api.HousingInfoDto;
import egovframework.domain.housing.api.HousingUpdateDto;
import egovframework.domain.housing.dao.HousingRepository;
import egovframework.domain.housing.entity.Housing;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HousingService {

    private final HousingRepository housingRepository;

    @Transactional(readOnly = true)
    public List<HousingAddrDto> getHousingLocationList(){
        return housingRepository
                .findAll()
                .stream()
                .map(housing -> housing.toHousingAddrDto())
                .toList();
    }

    @Transactional(readOnly = true)
    public HousingInfoDto getHousingInfo(Integer id) {
        return housingRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 id의 임대주택이 존재하지 않습니다."))
                .toHousingInfoDto();// orElseThrow?로 에러발생시키고 GlobalExceptionHandler로 에러 처리하기, 모르면 동료들한테 물어보기
    }

    @Transactional
    public HousingInfoDto updateHouseInfo(HousingUpdateDto housingUpdateDto) {
        Housing housing = housingRepository
                .findById(housingUpdateDto.getId())
                .orElseThrow(() -> new IllegalArgumentException("해당 id의 임대주택이 존재하지 않습니다."));
        return housing.updateHousing(housingUpdateDto).toHousingInfoDto();
    }

    @Transactional
    public void deleteHousing(Integer id) {
        Housing deletedHousing = housingRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 id의 임대주택이 존재하지 않습니다."));

        housingRepository.delete(deletedHousing);
    }
}
