package egovframework.domain.housingDetails.dao;

import egovframework.domain.housingDetails.entity.HousingDetails;
import egovframework.domain.housingType.entity.HousingType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HousingDetailsRepository extends JpaRepository<HousingDetails, Long> {

    Optional<HousingDetails> findTopByHousingTypeOrderByIdDesc(HousingType latestType);

    List<HousingDetails> findByHousingType(HousingType housingType);
}
