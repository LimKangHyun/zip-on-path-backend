package egovframework.domain.announce.dao;

import egovframework.domain.announce.entity.Housing;
import egovframework.domain.announce.entity.HousingType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HousingTypeRepository extends JpaRepository<HousingType, Integer> {
}
