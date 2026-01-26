package egovframework.domain.announce.app;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import egovframework.domain.announce.dao.AnnounceRepository;
import egovframework.domain.announce.dto.AnnounceUpdateRequest;
import egovframework.domain.announce.entity.Announce;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AnnounceServiceTest {

  @Mock
  AnnounceRepository announceRepository;

  @InjectMocks
  AnnounceService announceService;

  @Test
  @DisplayName("공고 리스트 전체조회 테스트 : 2개")
  void findAll() {
    // given
    Announce announce1 = new Announce(
        "name1",
        "type1",
        "SH",
        LocalDate.of(2026, 1, 26),
        LocalDate.of(2026, 2, 5)
    );

    Announce announce2 = new Announce(
        "name2",
        "type2",
        "SH",
        LocalDate.of(2026, 1, 26),
        LocalDate.of(2026, 2, 5)
    );

    when(announceRepository.findAll()).thenReturn(List.of(announce1, announce2));

    // when
    List<Announce> result = announceService.getAnnounceList();

    // then
    assertEquals(2, result.size());
    assertEquals("name1", result.get(0).getName());
    assertEquals("name2", result.get(1).getName());
  }

  @Test
  @DisplayName("공고 값 수정 테스트")
  void updateAnnounce_success() {

    // given
    Announce announce1 = new Announce(
        "name1",
        "type1",
        "SH",
        LocalDate.of(2026, 1, 26),
        LocalDate.of(2026, 2, 5)
    );

    when(announceRepository.findById(1)).thenReturn(Optional.of(announce1));

    AnnounceUpdateRequest request = new AnnounceUpdateRequest(
        1,
        "newName",
        "newType",
        "newOrganization",
        LocalDate.of(2026, 1, 26),
        LocalDate.of(2026, 2, 5)
    );

    // when
    announceService.updateAnnounce(request);

    // then
    assertEquals("newName", announce1.getName());
    assertEquals("newType", announce1.getType());
    assertEquals("newOrganization", announce1.getOrganization());

  }

}