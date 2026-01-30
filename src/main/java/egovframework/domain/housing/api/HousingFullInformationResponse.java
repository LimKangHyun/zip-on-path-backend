package egovframework.domain.housing.api;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.Query;

@Getter
@NoArgsConstructor
public class HousingFullInformationResponse {
    // 1. Housing (건물 정보)
    private String housingName;
    private String roadAddr;

    // 2. HousingType (유형 정보)
    private String housingTypeName;

    // 3. HousingDetails (상세 정보)
    private Long detailId;
    private Integer roomNo;
    private Double exclusiveArea;
    private Long firstDeposit;
    private Long firstFee;

    // ✅ JPQL에서 호출할 생성자 (순서와 타입이 정확해야 합니다!)
    public HousingFullInformationResponse(
        String housingName, String roadAddr,
        String housingTypeName,
        Long detailId, Integer roomNo, Double exclusiveArea,
        Long firstDeposit, Long firstFee) {

        this.housingName = housingName;
        this.roadAddr = roadAddr;
        this.housingTypeName = housingTypeName;
        this.detailId = detailId;
        this.roomNo = roomNo;
        this.exclusiveArea = exclusiveArea;
        this.firstDeposit = firstDeposit;
        this.firstFee = firstFee;
    }
}
