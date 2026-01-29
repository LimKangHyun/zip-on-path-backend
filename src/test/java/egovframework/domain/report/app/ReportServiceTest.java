package egovframework.domain.report.app;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import egovframework.domain.report.dao.ReportRepository;
import egovframework.domain.report.dto.ReportListResponse;
import egovframework.domain.report.dto.ReportResponse;
import egovframework.domain.report.entity.Report;
import egovframework.domain.report.mapper.ReportResolveMapper;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ReportErrorCode;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

class ReportServiceTest {

    @InjectMocks
    private ReportService reportService;

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private ReportResolveMapper reportResolveMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("페이징 조회 시 ReportListResponse가 정상적으로 반환되어야 함")
    void getReportList_returnsReportListResponse() {
        // given
        Report report1 = new Report();
        Report report2 = new Report();

        Pageable pageable = PageRequest.of(0, 10);
        Page<Report> reportPage = new PageImpl<>(List.of(report1, report2));

        // 각각의 ReportResponse에 프로퍼티 세팅
        ReportResponse response1 = new ReportResponse(1L, 101L, "타입A", "사유1", false, LocalDateTime.now());
        ReportResponse response2 = new ReportResponse(2L, 102L, "타입B", "사유2", true, LocalDateTime.now());

        when(reportRepository.findAll(pageable)).thenReturn(reportPage);
        when(reportResolveMapper.toResponse(report1)).thenReturn(response1);
        when(reportResolveMapper.toResponse(report2)).thenReturn(response2);

        // when
        ReportListResponse response = reportService.getReportList(pageable);

        // then
        assertEquals(2, response.reportList().size(), "조회된 Report 개수 확인");
        assertEquals(2, response.totalCount(), "총 Report 수 확인");
        assertEquals("타입A", response.reportList().get(0).type(), "첫 번째 Report type 확인");
        assertEquals("사유2", response.reportList().get(1).reason(), "사유2 확인");
        verify(reportRepository).findAll(pageable);
    }

    @Test
    @DisplayName("존재하는 Report ID로 resolveReport 호출 시 ReportResponse가 반환되어야 함")
    void resolveReport_existingId_returnsResolvedReport() {
        // given
        Long reportId = 1L;
        Report report = new Report();

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));
        when(reportRepository.save(report)).thenReturn(report);
        when(reportResolveMapper.toResponse(report)).thenReturn(
            new ReportResponse(
                1L, 101L, "타입A", "사유1", false, LocalDateTime.now()
            ));

        // when
        ReportResponse response = reportService.resolveReport(reportId);

        // then
        assertNotNull(response, "Resolved ReportResponse 확인");
        verify(reportRepository).findById(reportId);
        verify(reportRepository).save(report);
        verify(reportResolveMapper).toResponse(report);
    }

    @Test
    @DisplayName("존재하지 않는 Report ID로 resolveReport 호출 시 CustomException이 발생해야 함")
    void resolveReport_nonExistingId_throwsException() {
        // given
        Long reportId = 1L;
        when(reportRepository.findById(reportId)).thenReturn(Optional.empty());

        // when & then
        CustomException exception = assertThrows(CustomException.class,
            () -> reportService.resolveReport(reportId),
            "존재하지 않는 Report ID로 호출 시 예외 발생");

        assertEquals(ReportErrorCode.REPORT_NOT_FOUND, exception.getErrorCode(), "에러 코드 확인");
        verify(reportRepository).findById(reportId);
        verify(reportRepository, never()).save(any());
        verify(reportResolveMapper, never()).toResponse(any());
    }
}