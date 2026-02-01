package egovframework.domain.housingDetails;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import egovframework.domain.housing.entity.Housing;
import egovframework.domain.housingDetails.api.HousingDetailsListResponse;
import egovframework.domain.housingDetails.api.HousingDetailsResponse;
import egovframework.domain.housingDetails.api.HousingDetailsUpdateRequest;
import egovframework.domain.housingDetails.api.HousingDetailsUpdateResponse;
import egovframework.domain.housingDetails.app.HousingDetailsService;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class housingDetailsServiceTest {

    @InjectMocks
    private HousingDetailsService housingDetailsService;
    @Mock
    private HousingTypeRepository housingTypeRepository;
    @Mock
    private HousingDetailsRepository housingDetailsRepository;

    @Test
    @DisplayName("호실 상세 정보 조회 테스트 - 성공")
    public void getHousingDetailsSuccess() {
        // Given
        Long id = 1L;
        Housing housing = Housing.builder().id(1L).build();
        HousingType housingType = HousingType.builder().housing(housing).housingType("테스트타입").build();
        HousingDetails mockHousingDetails = HousingDetails.builder()
                                                .housingType(housingType)
                                                .roomNo(101)
                                                .roomCount(1)
                                                .personNumber(1)
                                                .floor(1)
                                                .commonArea(11.1111)
                                                .exclusiveArea(111.1111)
                                                .hasElevator(true)
                                                .heatingType("중앙난방")
                                                .firstDeposit(11L)
                                                .firstFee(1L)
                                                .build();
        when(housingDetailsRepository.findById(id)).thenReturn(Optional.of(mockHousingDetails));

        // When
        HousingDetailsResponse housingDetailsResponse = housingDetailsService.getHousingDetails(id);

        // Then
        assertThat(housingDetailsResponse.getHousingType().getHousingType()).isEqualTo(
            mockHousingDetails.getHousingType().getHousingType());
        assertThat(housingDetailsResponse.getRoomNo()).isEqualTo(mockHousingDetails.getRoomNo());
        assertThat(housingDetailsResponse.getFloor()).isEqualTo(mockHousingDetails.getFloor());
        assertThat(housingDetailsResponse.getCommonArea()).isEqualTo(
            mockHousingDetails.getCommonArea());
        assertThat(housingDetailsResponse.getExclusiveArea()).isEqualTo(
            mockHousingDetails.getExclusiveArea());
        assertThat(housingDetailsResponse.getHasElevator()).isEqualTo(
            mockHousingDetails.getHasElevator());
        assertThat(housingDetailsResponse.getHeatingType()).isEqualTo(
            mockHousingDetails.getHeatingType());
        assertThat(housingDetailsResponse.getFirstDeposit()).isEqualTo(
            mockHousingDetails.getFirstDeposit());
        assertThat(housingDetailsResponse.getFirstFee()).isEqualTo(
            mockHousingDetails.getFirstFee());

        verify(housingDetailsRepository, Mockito.times(1)).findById(id);
    }

    @Test
    @DisplayName("호실 상세 정보 조회 테스트 - 실패")
    public void getHousingDetailsFailure() {
        // Given
        Long id = 99L;
        when(housingDetailsRepository.findById(id)).thenReturn(Optional.empty());

        //When & Then
        assertThatThrownBy(() -> {
            housingDetailsService.getHousingDetails(id);
        })
            .isInstanceOf(CustomException.class)
            .hasMessageContaining("해당 호실 정보가 존재하지 않습니다.");

        //Verify
        verify(housingDetailsRepository).findById(id);
    }

    @Test
    @DisplayName("호실 리스트 정보 조회 테스트 - 성공")
    public void getHousingDetailsList() {
        // Given
        Housing housing = Housing.builder().id(1L).build();
        HousingType housingType1 = HousingType.builder().housing(housing).housingType("테스트타입").build();
        HousingType housingType2 = HousingType.builder().housing(housing).housingType("테스트타입").build();
        HousingDetails housingDetails1 = HousingDetails.builder()
                                             .housingType(housingType1)
                                             .roomNo(101)
                                             .personNumber(1)
                                             .exclusiveArea(24.5)
                                             .commonArea(10.2)
                                             .roomCount(1)
                                             .floor(1)
                                             .hasElevator(true)
                                             .heatingType("도시가스")
                                             .firstDeposit(10000000L)
                                             .firstFee(300000L)
                                             .build();

        HousingDetails housingDetails2 = HousingDetails.builder()
                                             .housingType(housingType2)
                                             .roomNo(202)
                                             .personNumber(2)
                                             .exclusiveArea(35.0)
                                             .commonArea(15.5)
                                             .roomCount(2)
                                             .floor(2)
                                             .hasElevator(true)
                                             .heatingType("지역난방")
                                             .firstDeposit(20000000L)
                                             .firstFee(450000L)
                                             .build();
        List<HousingDetails> housingList = List.of(housingDetails1, housingDetails2);
        when(housingDetailsRepository.findAll()).thenReturn(housingList);
        // When
        HousingDetailsListResponse housingDetailsListResponse = housingDetailsService.getHousingDetailsList();
        //then
        assertThat(housingDetailsListResponse).isNotNull();
        assertThat(housingDetailsListResponse.getHousingDetailsInfoResponseList().size()).isEqualTo(
            2);
        assertThat(housingDetailsListResponse.getHousingDetailsInfoResponseList().get(0)
                       .getRoomNo()).isEqualTo(
            housingDetails1.getRoomNo());
        assertThat(housingDetailsListResponse.getHousingDetailsInfoResponseList().get(1)
                       .getRoomNo()).isEqualTo(
            housingDetails2.getRoomNo());
        //verify
        verify(housingDetailsRepository).findAll();
    }

    @Test
    @DisplayName("호실 정보 수정 테스트 - 성공")
    public void updateHousingDetailsSuccess() {
        //Given
        Long id = 1L;
        Housing housing = Housing.builder().id(1L).build();
        HousingType housingType = HousingType.builder().housing(housing).housingType("테스트타입").build();
        HousingDetailsUpdateRequest housingDetailsUpdateRequest = HousingDetailsUpdateRequest.builder()
                                                                      .roomNo(999)
                                                                      .build();
        HousingDetails existHousingDetails = HousingDetails.builder()
                                                 .housingType(housingType)
                                                 .roomNo(101)
                                                 .personNumber(1)
                                                 .exclusiveArea(24.5)
                                                 .commonArea(10.2)
                                                 .roomCount(1)
                                                 .floor(1)
                                                 .hasElevator(true)
                                                 .heatingType("도시가스")
                                                 .firstDeposit(10000000L)
                                                 .firstFee(300000L)
                                                 .build();
        when(housingDetailsRepository.findById(id)).thenReturn(Optional.of(existHousingDetails));
        //When
        HousingDetailsUpdateResponse housingDetailsUpdateResponse = housingDetailsService.updateHousingDetails(
            id, housingDetailsUpdateRequest);
        //Then
        assertThat(housingDetailsUpdateResponse).isNotNull();
        assertThat(housingDetailsUpdateResponse.getRoomNo()).isEqualTo(
            housingDetailsUpdateRequest.getRoomNo());
    }

    @Test
    @DisplayName("호실 정보 수정 테스트 - 실패")
    public void updateHousingDetailsFailure() {
        // Given
        Long id = 99L;
        HousingDetailsUpdateRequest housingDetailsUpdateRequest = HousingDetailsUpdateRequest.builder()
                                                                      .roomNo(999)
                                                                      .build();
        when(housingDetailsRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        //When & Then
        assertThatThrownBy(() -> {
            housingDetailsService.updateHousingDetails(id, housingDetailsUpdateRequest);
        })
            .isInstanceOf(CustomException.class)
            .hasMessageContaining("해당 호실 정보가 존재하지 않습니다.");

        verify(housingDetailsRepository).findById(id);
    }

    @Test
    @DisplayName("호실 정보 삭제 테스트 - 성공")
    public void deleteHousingDetailsSuccess() {
        // Given
        Long id = 1L;
        Housing housing = Housing.builder().id(1L).build();
        HousingType housingType = HousingType.builder().housing(housing).housingType("테스트타입").build();
        HousingDetails existHousingDetails = HousingDetails.builder()
                                                 .housingType(housingType)
                                                 .roomNo(101)
                                                 .personNumber(1)
                                                 .exclusiveArea(24.5)
                                                 .commonArea(10.2)
                                                 .roomCount(1)
                                                 .floor(1)
                                                 .hasElevator(true)
                                                 .heatingType("도시가스")
                                                 .firstDeposit(10000000L)
                                                 .firstFee(300000L)
                                                 .build();
        when(housingDetailsRepository.findById(id)).thenReturn(Optional.of(existHousingDetails));
        // When
        housingDetailsService.deleteHousingDetails(id);
        // Then
        verify(housingDetailsRepository).findById(id);
        verify(housingDetailsRepository).delete(existHousingDetails);
    }

    @Test
    @DisplayName("호실 정보 삭제 테스트 - 실패")
    public void deleteHousingDetailsFailure() {

        Long nonExistId = 99L;
        when(housingDetailsRepository.findById(nonExistId)).thenReturn(Optional.empty());

        //When & Then
        assertThatThrownBy(() -> {
            housingDetailsService.deleteHousingDetails(nonExistId);
        })
            .isInstanceOf(CustomException.class)
            .hasMessageContaining("해당 호실 정보가 존재하지 않습니다.");

        //Verify
        verify(housingDetailsRepository).findById(nonExistId);
        verify(housingDetailsRepository, never()).delete(any());
    }

    @Test
    @DisplayName("주택 타입에 따른 호실 리스트 조회 - 성공")
    public void getHousingDetailsByHousingTypeSuccess() {
        Long housingTypeId = 1L;
        HousingType housingType = HousingType.builder()
                                      .id(housingTypeId)
                                      .housing(Housing.builder().id(1L).name("테스트집").build())
                                      .housingType("테스트타입")
                                      .build();
        when(housingTypeRepository.findById(housingTypeId)).thenReturn(Optional.ofNullable(housingType));
        when(housingDetailsRepository.findByHousingType(housingType)).thenReturn(List.of(
            HousingDetails.builder()
                .housingType(housingType)
                .roomNo(101)
                .personNumber(1)
                .exclusiveArea(24.5)
                .commonArea(10.2)
                .roomCount(1)
                .floor(1)
                .hasElevator(true)
                .heatingType("도시가스")
                .firstDeposit(10000000L)
                .firstFee(300000L)
                .build(),
            HousingDetails.builder()
                .housingType(housingType)
                .roomNo(202)
                .personNumber(2)
                .exclusiveArea(35.0)
                .commonArea(15.5)
                .roomCount(2)
                .floor(2)
                .hasElevator(true)
                .heatingType("지역난방")
                .firstDeposit(20000000L)
                .firstFee(450000L)
                .build()));

        //when
        HousingDetailsListResponse housingDetailsListResponse = housingDetailsService.getHousingDetailsByHousingType(housingTypeId);

        //Then
        assertThat(housingDetailsListResponse.getHousingDetailsInfoResponseList()).isNotNull();
        assertThat(housingDetailsListResponse.getHousingDetailsInfoResponseList().size()).isEqualTo(2);
        assertThat(housingDetailsListResponse.getHousingDetailsInfoResponseList().get(0).getHousingType().getHousingType()).isEqualTo(housingType.getHousingType());
        assertThat(housingDetailsListResponse.getHousingDetailsInfoResponseList().get(0).getRoomNo()).isEqualTo(101);
        assertThat(housingDetailsListResponse.getHousingDetailsInfoResponseList().get(1).getHousingType().getHousingType()).isEqualTo(housingType.getHousingType());
        assertThat(housingDetailsListResponse.getHousingDetailsInfoResponseList().get(1).getRoomNo()).isEqualTo(202);

    }
}
