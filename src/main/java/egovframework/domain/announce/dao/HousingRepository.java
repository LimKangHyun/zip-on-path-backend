package egovframework.domain.announce.dao;

import egovframework.domain.announce.entity.Housing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HousingRepository extends JpaRepository<Housing, Integer> {
}
