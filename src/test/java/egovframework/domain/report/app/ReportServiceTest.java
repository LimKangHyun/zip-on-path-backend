package egovframework.domain.report.app;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import egovframework.domain.report.dao.ReportRepository;
import egovframework.domain.report.dto.AdminReportResponse;
import egovframework.domain.report.dto.ReportItemListResponse;
import egovframework.domain.report.dto.ReportItemResponse;
import egovframework.domain.report.entity.Report;
import egovframework.domain.report.mapper.ReportMapper;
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
    private ReportMapper reportMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("페이징 조회 시 ReportSummaryListResponse가 정상적으로 반환되어야 함")
    void getReportList_returnsReportSummaryListResponse() {
        // given
        Pageable pageable = PageRequest.of(0, 10);

        ReportItemResponse response1 =
            new ReportItemResponse(
                1L,
                "타입A",
                "공고1",
                1L,
                "주택명1",
                LocalDateTime.of(2026, 2, 15, 0, 0),
                LocalDateTime.of(2026, 8, 15, 0, 0),
                false
            );

        ReportItemResponse response2 =
            new ReportItemResponse(
                2L,
                "타입B",
                "공고2",
                2L,
                "주택명2",
                LocalDateTime.of(2026, 3, 15, 0, 0),
                LocalDateTime.of(2026, 8, 20, 0, 0),
                true
            );

        Page<ReportItemResponse> reportPage =
            new PageImpl<>(List.of(response1, response2), pageable, 2);

        when(reportRepository.findReportSummaries(pageable))
            .thenReturn(reportPage);

        // when
        ReportItemListResponse result =
            reportService.getReportList(pageable);

        // then
        assertEquals(2, result.content().size(), "조회된 Report 개수 확인");
        assertEquals(2, result.numberOfElements(), "총 Report 수 확인");

        assertEquals("타입A", result.content().get(0).type());
        assertEquals("공고2", result.content().get(1).announceName());
        assertEquals(LocalDateTime.of(2026, 2, 15, 0, 0), result.content().get(0).startDate());
        assertEquals(LocalDateTime.of(2026, 8, 15, 0, 0), result.content().get(0).endDate());
        assertTrue(result.content().get(1).resolved());
        verify(reportRepository).findReportSummaries(pageable);
    }

    @Test
    @DisplayName("존재하는 Report ID로 resolveReport 호출 시 ReportResponse가 반환되어야 함")
    void resolveReport_existingId_returnsResolvedReport() {
        // given
        Long reportId = 1L;
        Report report = new Report();

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));
        when(reportRepository.save(report)).thenReturn(report);
        when(reportMapper.toReportResponse(report)).thenReturn(new AdminReportResponse(
            1L, 101L, "타입A", "사유1", false));

        // when
        AdminReportResponse response = reportService.resolveReport(reportId);

        // then
        assertNotNull(response, "Resolved ReportResponse 확인");
        verify(reportRepository).findById(reportId);
        verify(reportRepository).save(report);
        verify(reportMapper).toReportResponse(report);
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
        verify(reportMapper, never()).toReportResponse(any());
    }
}