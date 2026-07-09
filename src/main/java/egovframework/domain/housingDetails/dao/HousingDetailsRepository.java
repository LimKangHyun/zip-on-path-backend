package egovframework.domain.housingDetails.dao;

import egovframework.domain.housingDetails.entity.HousingDetails;
import egovframework.domain.housingType.entity.HousingType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HousingDetailsRepository extends JpaRepository<HousingDetails, Long> {

    Optional<HousingDetails> findTopByHousingTypeOrderByIdDesc(HousingType latestType);

    @Query("""
        select hd
        from HousingDetails hd
        join fetch hd.housingType
        where hd.housingType = :housingType
    """)
    List<HousingDetails> findByHousingType(
        @Param("housingType") HousingType housingType
    );
}
