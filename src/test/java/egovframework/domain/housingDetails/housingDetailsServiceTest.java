package egovframework.domain.housingDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.beans.BeanUtils.instantiateClass;

import egovframework.domain.housing.entity.Housing;
import egovframework.domain.housingDetails.api.*;
import egovframework.domain.housingDetails.app.HousingDetailsService;
import egovframework.domain.housingDetails.dao.HousingDetailsRepository;
import egovframework.domain.housingDetails.entity.HousingDetails;
import egovframework.domain.housingType.dao.HousingTypeRepository;
import egovframework.domain.housingType.entity.HousingType;
import egovframework.global.errorcode.CustomException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class HousingDetailsServiceTest {

    @InjectMocks
    private HousingDetailsService housingDetailsService;

    @Mock
    private HousingTypeRepository housingTypeRepository;

    @Mock
    private HousingDetailsRepository housingDetailsRepository;

    private Housing createHousing(Long id) {
        GeometryFactory factory =
            new GeometryFactory(new PrecisionModel(), 5186);

        Housing housing = instantiateClass(Housing.class);

        ReflectionTestUtils.setField(housing, "name", "테스트주택");
        ReflectionTestUtils.setField(housing, "roadAddr", "서울시 테스트구");
        ReflectionTestUtils.setField(
            housing,
            "point",
            factory.createPoint(new Coordinate(190520.0, 442650.0))
        );
        ReflectionTestUtils.setField(housing, "id", id);

        return housing;
    }

    private HousingType createHousingType(Long id, Housing housing) {
        HousingType housingType = instantiateClass(HousingType.class);

        ReflectionTestUtils.setField(housingType, "id", id);
        ReflectionTestUtils.setField(housingType, "housing", housing);
        ReflectionTestUtils.setField(housingType, "housingType", "테스트타입");
        ReflectionTestUtils.setField(housingType, "housingDetails", new ArrayList<>());

        return housingType;
    }

    private HousingDetails createHousingDetails(
        Long id,
        HousingType housingType,
        int roomNo
    ) {
        HousingDetails details = new HousingDetails(
            housingType,
            roomNo,
            1,
            1.0d,
            1.0d,
            10,
            5,
            true,
            "도시가스",
            10000000L,
            300000L,
            10000000L,
            300000L,
            10000000L,
            300000L
        );
        ReflectionTestUtils.setField(details, "id", id);
        return details;
    }

    @Test
    @DisplayName("호실 상세 정보 조회 - 성공")
    void getHousingDetailsSuccess() {
        // given
        Housing housing = createHousing(1L);
        HousingType housingType = createHousingType(1L, housing);
        HousingDetails housingDetails = createHousingDetails(1L, housingType, 101);

        when(housingDetailsRepository.findById(1L))
            .thenReturn(Optional.of(housingDetails));

        // when
        HousingDetailsResponse response =
            housingDetailsService.getHousingDetails(1L);

        // then
        assertThat(response.getRoomNo()).isEqualTo(101);
        assertThat(response.getHousingType().getHousingType())
            .isEqualTo("테스트타입");

        verify(housingDetailsRepository).findById(1L);
    }

    @Test
    @DisplayName("호실 상세 정보 조회 - 실패")
    void getHousingDetailsFailure() {
        when(housingDetailsRepository.findById(99L))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
            housingDetailsService.getHousingDetails(99L))
            .isInstanceOf(CustomException.class)
            .hasMessageContaining("해당 호실 정보가 존재하지 않습니다.");

        verify(housingDetailsRepository).findById(99L);
    }

    @Test
    @DisplayName("호실 리스트 조회 - 성공")
    void getHousingDetailsListSuccess() {
        Housing housing = createHousing(1L);

        HousingType type1 = createHousingType(1L, housing);
        HousingType type2 = createHousingType(2L, housing);

        HousingDetails d1 = createHousingDetails(1L, type1, 101);
        HousingDetails d2 = createHousingDetails(2L, type2, 202);

        when(housingDetailsRepository.findAll())
            .thenReturn(List.of(d1, d2));

        HousingDetailsListResponse response =
            housingDetailsService.getHousingDetailsList();

        assertThat(response.getHousingDetailsInfoResponseList()).hasSize(2);
        assertThat(response.getHousingDetailsInfoResponseList().get(0).getRoomNo())
            .isEqualTo(101);
        assertThat(response.getHousingDetailsInfoResponseList().get(1).getRoomNo())
            .isEqualTo(202);

        verify(housingDetailsRepository).findAll();
    }

    @Test
    @DisplayName("호실 정보 수정 - 성공")
    void updateHousingDetailsSuccess() {
        Housing housing = createHousing(1L);
        HousingType housingType = createHousingType(1L, housing);
        HousingDetails details = createHousingDetails(1L, housingType, 101);

        HousingDetailsUpdateRequest request =
            HousingDetailsUpdateRequest.builder()
                .roomNo(999)
                .build();

        when(housingDetailsRepository.findById(1L))
            .thenReturn(Optional.of(details));

        HousingDetailsUpdateResponse response =
            housingDetailsService.updateHousingDetails(1L, request);

        assertThat(response.getRoomNo()).isEqualTo(999);
    }

    @Test
    @DisplayName("호실 정보 수정 - 실패")
    void updateHousingDetailsFailure() {
        HousingDetailsUpdateRequest request =
            HousingDetailsUpdateRequest.builder()
                .roomNo(999)
                .build();

        when(housingDetailsRepository.findById(99L))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
            housingDetailsService.updateHousingDetails(99L, request))
            .isInstanceOf(CustomException.class)
            .hasMessageContaining("해당 호실 정보가 존재하지 않습니다.");
    }

    @Test
    @DisplayName("호실 정보 삭제 - 성공")
    void deleteHousingDetailsSuccess() {
        Housing housing = createHousing(1L);
        HousingType housingType = createHousingType(1L, housing);
        HousingDetails details = createHousingDetails(1L, housingType, 101);

        when(housingDetailsRepository.findById(1L))
            .thenReturn(Optional.of(details));

        housingDetailsService.deleteHousingDetails(1L);

        verify(housingDetailsRepository).delete(details);
    }

    @Test
    @DisplayName("호실 정보 삭제 - 실패")
    void deleteHousingDetailsFailure() {
        when(housingDetailsRepository.findById(99L))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
            housingDetailsService.deleteHousingDetails(99L))
            .isInstanceOf(CustomException.class);

        verify(housingDetailsRepository, never()).delete(any());
    }

    @Test
    @DisplayName("주택 타입별 호실 조회 - 성공")
    void getHousingDetailsByHousingTypeSuccess() {
        Housing housing = createHousing(1L);
        HousingType housingType = createHousingType(1L, housing);

        HousingDetails d1 = createHousingDetails(1L, housingType, 101);
        HousingDetails d2 = createHousingDetails(2L, housingType, 202);

        when(housingTypeRepository.findById(1L))
            .thenReturn(Optional.of(housingType));
        when(housingDetailsRepository.findByHousingType(housingType))
            .thenReturn(List.of(d1, d2));

        HousingDetailsListResponse response =
            housingDetailsService.getHousingDetailsByHousingType(1L);

        assertThat(response.getHousingDetailsInfoResponseList()).hasSize(2);
        assertThat(response.getHousingDetailsInfoResponseList().get(0).getRoomNo())
            .isEqualTo(101);
    }
}