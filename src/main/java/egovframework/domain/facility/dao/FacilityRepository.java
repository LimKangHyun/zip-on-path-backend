package egovframework.domain.facility.dao;

import egovframework.domain.announce.entity.Housing;
import egovframework.domain.facility.entity.Facility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityRepository extends JpaRepository<Facility, Integer> {
}
