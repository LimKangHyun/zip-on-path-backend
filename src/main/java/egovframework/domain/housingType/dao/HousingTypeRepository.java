package egovframework.domain.housingType.dao;

import egovframework.domain.housing.entity.Housing;
import egovframework.domain.housingType.entity.HousingType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HousingTypeRepository extends JpaRepository<HousingType, Long> {

    List<HousingType> findAllByHousingIdOrderByIdDesc(Long housingId);

    Long housing(Housing housing);
}
