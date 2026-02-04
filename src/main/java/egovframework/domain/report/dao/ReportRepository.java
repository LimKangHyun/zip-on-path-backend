package egovframework.domain.report.dao;

import egovframework.domain.report.dto.ReportItemResponse;
import egovframework.domain.report.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    @Query("""
        SELECT new egovframework.domain.report.dto.ReportItemResponse(
            r.id,
            r.type,
            a.name,
            h.id,
            h.name,
            a.startDate,
            a.endDate,
            r.resolved
        )
        FROM Report r
        LEFT JOIN r.housing h
        LEFT JOIN h.announce a
    """)
    Page<ReportItemResponse> findReportSummaries(Pageable pageable);

}
