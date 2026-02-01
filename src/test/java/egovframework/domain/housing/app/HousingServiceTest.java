package egovframework.domain.housing.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import egovframework.domain.housing.api.FacilityFilterRequest;
import egovframework.domain.housing.api.FeatureCollectionResponse;
import egovframework.domain.housing.api.HousingAddrResponse;
import egovframework.domain.housing.api.HousingInfoResponse;
import egovframework.domain.housing.api.HousingInitResponse;
import egovframework.domain.housing.api.HousingUpdateRequest;
import egovframework.domain.housing.dao.HousingRepository;
import egovframework.domain.housing.entity.Housing;
import egovframework.domain.housingDetails.dao.HousingDetailsRepository;
import egovframework.domain.housingDetails.entity.HousingDetails;
import egovframework.domain.housingType.dao.HousingTypeRepository;
import egovframework.domain.housingType.entity.HousingType;
import egovframework.global.errorcode.CustomException;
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

@ExtendWith(MockitoExtension.class)
public class HousingServiceTest {

    @InjectMocks
    private HousingService housingService;
    @Mock
    private HousingRepository housingRepository;
    @Mock
    private HousingDetailsRepository housingDetailsRepository;
    @Mock
    private HousingTypeRepository housingTypeRepository;

    @Test
    @DisplayName("주택 위치 리스트 조회 테스트 - 성공")
    public void getHousingLocationListSuccess() {
        //given
        Housing housing1 = Housing.builder().id(1L).name("행복주택1").roadAddr("서울").build();
        Housing housing2 = Housing.builder().id(2L).name("행복주택2").roadAddr("경기").build();
        List<Housing> mockList = List.of(housing1, housing2);
        when(housingRepository.findAll()).thenReturn(mockList);
        //when
        List<HousingAddrResponse> resultHousingAddrDtoList = housingService.getHousingLocationList();
        //then
        assertThat(resultHousingAddrDtoList).isNotNull();
        assertThat(resultHousingAddrDtoList.size()).isEqualTo(2);
        assertThat(resultHousingAddrDtoList.get(0).getRoadAddr()).isEqualTo(
            housing1.getRoadAddr());
        assertThat(resultHousingAddrDtoList.get(1).getRoadAddr()).isEqualTo(
            housing2.getRoadAddr());
        //verify
        verify(housingRepository).findAll();
    }

    @Test
    @DisplayName("주택 정보 조회 테스트 - 성공")
    public void getHousingSuccess() {
        //Given
        Long id = 1L;
        Housing housing = Housing.builder()
                              .id(id)
                              .name("행복주택")
                              .build();
        when(housingRepository.findById(id)).thenReturn(Optional.of(housing));

        //when
        HousingInfoResponse resultHousingDto = housingService.getHousingInfo(id);

        //then
        assertThat(resultHousingDto).isNotNull();
        assertThat(resultHousingDto.getName()).isEqualTo(housing.getName());

        //verify
        verify(housingRepository).findById(id);
    }

    @Test
    @DisplayName("주택 정보 조회 테스트 - 실패")
    public void getHousingFailure() {
        //Given
        Long findId = 1L;
        when(housingRepository.findById(findId)).thenReturn(Optional.empty());

        //When & Then
        assertThatThrownBy(() -> {
            housingService.getHousingInfo(findId);
        })
            .isInstanceOf(CustomException.class)
            .hasMessageContaining("해당 주택 정보가 존재하지 않습니다.");
        //Verify
        verify(housingRepository).findById(findId);
    }

    @Test
    @DisplayName("편의시설 필터링 주택 조회 테스트")
    public void getFacilityFilterHousingSuccess() {
        GeometryFactory factory = new GeometryFactory(new PrecisionModel(), 5186);

        //Given
        Housing house = Housing.builder()
                            .id(1L)
                            .name("테스트 주택")
                            .roadAddr("서울특별시 구로구")
                            .point(factory.createPoint(new Coordinate(190520.0, 442650.0)))
                            .build();

        FacilityFilterRequest request = FacilityFilterRequest.builder()
                                            .district("구로구")
                                            .facilityCategory(List.of("편의점", "약국"))
                                            .radius(500)
                                            .build();

        when(housingRepository.findByRoadAddrContaining("구로구")).thenReturn(List.of(house));
        when(housingRepository.existsByFacilityFilter(eq(190520.0), eq(442650.0), anyList(), anyInt()))
            .thenReturn(2);

        // When
        FeatureCollectionResponse result = housingService.getFacilityFilterHousing(request);

        // Then
        assertThat(result.getFeatures().size()).isEqualTo(1);
    }

    @Test
    @DisplayName("주택 정보 수정 테스트 - 성공")
    public void updateHousingSuccess() {
        // Given
        Long id = 1L;
        Housing existingHousing = Housing.builder()
                                      .id(id)
                                      .name("before name")
                                      .build();
        HousingUpdateRequest housingUpdateRequest = HousingUpdateRequest.builder()
                                                        .id(id)
                                                        .name("new name")
                                                        .build();
        when(housingRepository.findById(id)).thenReturn(Optional.of(existingHousing));

        // When
        HousingInfoResponse resultHousingInfoDto = housingService.updateHouseInfo(
            housingUpdateRequest);

        // Then
        assertThat(resultHousingInfoDto.getName()).isEqualTo("new name");

        // verify
        verify(housingRepository).findById(id);
    }

    @Test
    @DisplayName("주택 정보 수정 테스트 - 실패")
    public void updateHousingFailure() {
        // Given
        HousingUpdateRequest housingUpdateRequest = HousingUpdateRequest.builder()
                                                        .id(1L)
                                                        .name("after name")
                                                        .build();
        when(housingRepository.findById(housingUpdateRequest.getId())).thenReturn(Optional.empty());
        // When & Then
        assertThatThrownBy(() -> {
            housingService.updateHouseInfo(housingUpdateRequest);
        }).hasMessageContaining("해당 주택 정보가 존재하지 않습니다.");

        // Verify
        verify(housingRepository).findById(housingUpdateRequest.getId());

    }

    @Test
    @DisplayName("주택 정보 삭제 테스트 - 성공")
    public void deleteHousingSuccess() {
        // Given
        Long id = 1L;
        Housing deletedHousing = Housing.builder()
                                     .id(id)
                                     .name("deleted housing name")
                                     .build();
        when(housingRepository.findById(deletedHousing.getId())).thenReturn(
            Optional.of(deletedHousing));

        // When
        housingService.deleteHousing(id);

        // Then & Verify
        verify(housingRepository).findById(id);
        verify(housingRepository).delete(deletedHousing);
    }

    @Test
    @DisplayName("주택 정보 삭제 테스트 - 실패")
    public void deleteHousingFailure() {
        //Given
        Long nonExistId = 99L;
        when(housingRepository.findById(nonExistId)).thenReturn(Optional.empty());

        //When & Then
        assertThatThrownBy(() -> {
            housingService.deleteHousing(nonExistId);
        })
            .isInstanceOf(CustomException.class)
            .hasMessageContaining("해당 주택 정보가 존재하지 않습니다.");

        //Verify
        verify(housingRepository).findById(nonExistId);
        verify(housingRepository, never()).delete(any());
    }

    @Test
    @DisplayName("주택 리스트 GeoJSON 조회 테스트 - 성공")
    public void getFeatureCollectionSuccess() {
        // Given
        GeometryFactory factory = new GeometryFactory(new PrecisionModel(), 4326);

        Housing housing1 = Housing.builder()
                               .id(1L)
                               .name("서초 청년 매입임대")
                               .roadAddr("서울특별시 서초구 서초대로 123")
                               .point(factory.createPoint(new Coordinate(127.0123, 37.4843)))
                               .build();
        Housing housing2 = Housing.builder()
                               .id(2L)
                               .name("성수동 사회주택")
                               .roadAddr("서울특별시 성동구 아차산로 45")
                               .point(factory.createPoint(new Coordinate(127.0567, 37.5445)))
                               .build();
        List<Housing> mockList = List.of(housing1, housing2);
        when(housingRepository.findAll()).thenReturn(mockList);

        // When
        FeatureCollectionResponse featureCollectionResponse = housingService.getFeatureCollection();

        // Then
        assertThat(featureCollectionResponse).isNotNull();
        assertThat(featureCollectionResponse.getFeatures()).hasSize(2);
        assertThat(featureCollectionResponse.getFeatures().get(0).getProperties().get("name"))
            .isEqualTo("서초 청년 매입임대");
        assertThat(featureCollectionResponse.getFeatures().get(1).getProperties().get("name"))
            .isEqualTo("성수동 사회주택");
        assertThat(featureCollectionResponse.getProperties()).containsEntry("name",
            "임대 주택 포인트 레이어");

        // Verify
        verify(housingRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("초기 주택 정보 전송 테스트 - 성공")
    public void getHousingInitInfoSuccess() {
        //Given
        Housing housing = Housing.builder().id(1L).name("test-housing").build();
        HousingType housingType1 = HousingType.builder().housing(housing).housingType("test-type1")
                                      .build();
        HousingType housingType2 = HousingType.builder().housing(housing).housingType("test-type2").build();
        List<HousingType> housingTypeList = List.of(housingType1, housingType2);
        HousingDetails housingDetails = HousingDetails.builder()
                                            .id(1L)
                                            .housingType(housingType1)
                                            .build();
        when(housingRepository.findById(housing.getId())).thenReturn(Optional.of(housing));
        when(housingTypeRepository.findAllByHousingIdOrderByIdDesc(housing.getId())).thenReturn(housingTypeList);
        when(housingDetailsRepository.findByHousingType(housingType1)).thenReturn(List.of(housingDetails));
        //When
        HousingInitResponse housingInitResponse = housingService.getHousingInitInfo(housing.getId());

        //Then
        assertThat(housingInitResponse).isNotNull();
        assertThat(housingInitResponse.getHousingId()).isEqualTo(housing.getId());
        assertThat(housingInitResponse.getTypeList().size()).isEqualTo(housingTypeList.size());
        assertThat(housingInitResponse.getDefaultDetailsList().size()).isEqualTo(1);
        assertThat(housingInitResponse.getDefaultDetailsList().get(0).getId()).isEqualTo(1L);
        assertThat(housingInitResponse.getDefaultDetailsList().get(0).getHousingType().getHousingType()).isEqualTo("test-type1");
    }
}
