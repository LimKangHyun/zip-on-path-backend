package egovframework.domain.report.dao;

import egovframework.domain.facility.entity.Facility;
import egovframework.domain.report.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportRepository extends JpaRepository<Report, Integer> {
}
