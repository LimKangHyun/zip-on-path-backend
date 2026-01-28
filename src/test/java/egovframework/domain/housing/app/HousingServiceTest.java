package egovframework.domain.housing.app;

import egovframework.domain.housing.api.FeatureCollectionResponse;
import egovframework.domain.housing.api.HousingAddrResponse;
import egovframework.domain.housing.api.HousingInfoResponse;
import egovframework.domain.housing.api.HousingUpdateRequest;
import egovframework.domain.housing.app.HousingService;
import egovframework.domain.housing.dao.HousingRepository;
import egovframework.domain.housing.entity.Housing;
import egovframework.global.errorcode.CustomException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HousingServiceTest {

    @InjectMocks
    private HousingService housingService;
    @Mock
    private HousingRepository housingRepository;

    @Test
    @DisplayName("주택 위치 리스트 조회 테스트 - 성공")
    public void getHousingLocationListSuccess() {
        //given
        Housing housing1 = Housing.builder().id(1).name("행복주택1").roadAddr("서울").build();
        Housing housing2 = Housing.builder().id(2).name("행복주택2").roadAddr("경기").build();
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
        Integer id = 1;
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
        Integer findId = 1;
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
    @DisplayName("주택 정보 수정 테스트 - 성공")
    public void updateHousingSuccess() {
        // Given
        Integer id = 1;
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
        HousingInfoResponse resultHousingInfoDto = housingService.updateHouseInfo(housingUpdateRequest);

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
                                                .id(1)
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
        Integer id = 1;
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
        Integer nonExistId = 99;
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
    public void getFeatureCollectionSuccess(){
        // Given
        GeometryFactory factory = new GeometryFactory(new PrecisionModel(), 4326);

        Housing housing1 = Housing.builder()
                               .id(1)
                               .name("서초 청년 매입임대")
                               .roadAddr("서울특별시 서초구 서초대로 123")
                               .firstDeposit(45000000L)
                               .firstFee(350000L)
                               .point(factory.createPoint(new Coordinate(127.0123, 37.4843)))
                               .build();
        Housing housing2 = Housing.builder()
                               .id(2)
                               .name("성수동 사회주택")
                               .roadAddr("서울특별시 성동구 아차산로 45")
                               .firstDeposit(30000000L)
                               .firstFee(280000L)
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
        assertThat(featureCollectionResponse.getProperties()).containsEntry("name", "임대 주택 포인트 레이어");

        // Verify
        verify(housingRepository, times(1)).findAll();
    }
}
