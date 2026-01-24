package egovframework.domain.housing.app;

import egovframework.domain.housing.api.HousingAddrDto;
import egovframework.domain.housing.dao.HousingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HousingService {

    private final HousingRepository housingRepository;

    @Transactional(readOnly = true)
    public List<HousingAddrDto> getHouingLocatoinList(){

        return housingRepository
                .findAll()
                .stream()
                .map(housing -> housing.toHousingAddrDto())
                .toList();
    }
}
