package egovframework.domain.announce.dao;

import egovframework.domain.announce.entity.Announce;
import egovframework.domain.announce.entity.AnnounceOrg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnounceRepository extends JpaRepository<Announce, Long> {

    boolean existsByCode(Long code);

    Announce findTop1ByOrganizationOrderByIdDesc(AnnounceOrg organization);

}
