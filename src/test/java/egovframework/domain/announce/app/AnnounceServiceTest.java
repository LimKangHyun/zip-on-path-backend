package egovframework.domain.announce.app;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import egovframework.domain.announce.dao.AnnounceRepository;
import egovframework.domain.announce.dto.AnnounceCreateRequest;
import egovframework.domain.announce.dto.AnnounceInfoResponse;
import egovframework.domain.announce.dto.AnnounceUpdateRequest;
import egovframework.domain.announce.entity.Announce;
import egovframework.domain.announce.entity.AnnounceOrg;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AnnounceServiceTest {

    @Mock
    AnnounceRepository announceRepository;

    @InjectMocks
    AnnounceService announceService;

    private Announce announce1;

    @BeforeEach
    void setUp() {

        announce1 = new Announce(
            1234L,
            "name1",
            "type1",
            AnnounceOrg.LH,
            LocalDateTime.of(2026, 1, 26, 0, 0),
            LocalDateTime.of(2026, 2, 5, 0, 0)
        );
    }

    @Test
    @DisplayName("공고 리스트 전체조회 테스트 : 2개")
    void findAll() {

        // given
        Announce announce2 = new Announce(
            4321L,
            "name2",
            "type2",
            AnnounceOrg.SH,
            LocalDateTime.of(2026, 1, 26, 0, 0),
            LocalDateTime.of(2026, 2, 5, 0, 0)
        );

        when(announceRepository.findAll()).thenReturn(List.of(announce1, announce2));

        // when
        List<AnnounceInfoResponse> result = announceService.getAnnounceList();

        // then
        assertEquals(2, result.size());
        assertEquals("name1", result.get(0).getName());
        assertEquals("name2", result.get(1).getName());
    }

    @Test
    @DisplayName("공고 값 수정 테스트")
    void updateAnnounce_success() {

        // given
        when(announceRepository.findById(1L)).thenReturn(Optional.of(announce1));

        AnnounceUpdateRequest request = new AnnounceUpdateRequest(
            1L,
            LocalDateTime.of(2026, 1, 27, 0, 0),
            LocalDateTime.of(2026, 2, 6, 0, 0)
        );

        // when
        announceService.updateAnnounce(request);

        // then
        assertEquals(LocalDateTime.of(2026, 1, 27, 0, 0), announce1.getStartDate());
        assertEquals(LocalDateTime.of(2026, 2, 6, 0, 0), announce1.getEndDate());
    }

    @Test
    @DisplayName("공고 생성 테스트")
    void createAnnounce() {

        AnnounceCreateRequest request = new AnnounceCreateRequest(
            1234L,
            "newName",
            "newType",
            "LH",
            LocalDateTime.of(2026, 1, 26, 0, 0),
            LocalDateTime.of(2026, 2, 5, 0, 0)
        );

        // given
        when(announceRepository.save(any(Announce.class)))
            .thenAnswer(result -> result.getArgument(0));

        // when
        announceService.createAnnounce(request);

        // then
        ArgumentCaptor<Announce> captor = ArgumentCaptor.forClass(Announce.class);
        verify(announceRepository).save(captor.capture());

        Announce saved = captor.getValue();

        assertEquals("newName", saved.getName());
        assertEquals("newType", saved.getType());
        assertEquals(AnnounceOrg.LH, saved.getOrganization());
        assertEquals(LocalDateTime.of(2026, 1, 26, 0, 0), saved.getStartDate());
        assertEquals(LocalDateTime.of(2026, 2, 5, 0, 0), saved.getEndDate());
    }

    @Test
    @DisplayName("공고 삭제 테스트")
    void deleteAnnounce() {
        // given
        Long id = 1L;
        when(announceRepository.findById(id)).thenReturn(Optional.of(announce1));

        // when
        announceService.deleteAnnounce(id);

        // then
        verify(announceRepository).findById(id);
        verify(announceRepository).delete(announce1);
    }

}