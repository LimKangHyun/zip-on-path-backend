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
        "from team1.facility f " +
        "where f.facility_category in (:categories) " +
        "and public.ST_DWithin(" +
        "      f.facility_coordinate, " +
        "      public.ST_SetSRID(public.ST_MakePoint(CAST(:x AS double precision), CAST(:y AS double precision)), 5186), " +
        "      :radius" +
        ");"
        , nativeQuery = true)
    int existsByFacilityFilter(@Param("x") double x,
        @Param("y") double y,
        @Param("categories") List<String> categories,
        @Param("radius") int radius);

    Optional<Housing> findByRoadAddr(String roadAddr);

    @Query("""
        select h
        from Housing h
        left join fetch h.housingTypes
        where h.id = :id
    """)
    Optional<Housing> findWithHousingTypesById(
            @Param("id") Long id
    );
}