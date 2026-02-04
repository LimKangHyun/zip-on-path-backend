package egovframework.domain.housing.dao;

import egovframework.domain.housing.entity.Housing;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HousingRepository extends JpaRepository<Housing, Long> {

    List<Housing> findByRoadAddrContaining(String roadAddr);

    @Query(value = "select count(distinct f.facility_category) " +
                       "from facility f " +
                       "where 1=1 " +
                       "and f.facility_category in (:categories) " +
                       "and ST_DWithin(f.facility_coordinate, ST_SetSRID(ST_MakePoint(:x, :y), 5186), :radius); "
              , nativeQuery = true)
    int existsByFacilityFilter(@Param("x") double x, @Param("y") double y,
        @Param("categories") List<String> categories, @Param("radius") int radius);

    boolean existsByRoadAddr(String roadAddr);

    Optional<Housing> findByRoadAddr(String roadAddr);
}
