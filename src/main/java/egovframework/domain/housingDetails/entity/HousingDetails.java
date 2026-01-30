package egovframework.domain.housingDetails.entity;

import egovframework.domain.housingDetails.api.HousingDetailsUpdateRequest;
import egovframework.domain.housingType.entity.HousingType;
import egovframework.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.Assert;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HousingDetails extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "housing_type_id")
    private HousingType housingType;

    @Column(name = "room_no", nullable = false)
    private Integer roomNo;

    @Column(name = "person_number", nullable = false)
    private Integer personNumber;

    @Column(name = "exclusive_area", nullable = false)
    private Double exclusiveArea;

    @Column(name = "common_area", nullable = false)
    private Double commonArea;

    @Column(name = "room_count", nullable = false)
    private Integer roomCount;

    @Column(name = "floor", nullable = false)
    private Integer floor;

    @Column(name = "has_elevator", nullable = false)
    private Boolean hasElevator;

    @Column(name = "heating_type", nullable = false)
    private String heatingType;

    @Column(name = "first_deposit", nullable = false)
    private Long firstDeposit;

    @Column(name = "second_deposit")
    private Long secondDeposit;

    @Column(name = "third_deposit")
    private Long thirdDeposit;

    @Column(name = "first_fee", nullable = false)
    private Long firstFee;

    @Column(name = "second_fee")
    private Long secondFee;

    @Column(name = "third_fee")
    private Long thirdFee;

    @Builder
    public HousingDetails(HousingType housingType, Integer roomNo, Integer personNumber,
        Double exclusiveArea, Double commonArea, Integer roomCount,
        Integer floor, Boolean hasElevator, String heatingType,
        Long firstDeposit, Long secondDeposit, Long thirdDeposit,
        Long firstFee, Long secondFee, Long thirdFee) {

        // 필수 값 검증 (선택 사항이지만 추천)
        Assert.notNull(housingType, "housingType은 필수입니다.");
        Assert.notNull(roomNo, "roomNo 필수입니다.");
        Assert.notNull(personNumber, "personNumber 필수입니다.");
        Assert.notNull(exclusiveArea, "exclusiveArea 필수입니다.");
        Assert.notNull(commonArea, "commonArea 필수입니다.");
        Assert.notNull(roomCount, "roomCount 필수입니다.");
        Assert.notNull(floor, "floor 필수입니다.");
        Assert.notNull(hasElevator, "hasElevator 필수입니다.");
        Assert.notNull(heatingType, "heatingType 필수입니다.");
        Assert.notNull(firstDeposit, "firstDeposit 필수입니다.");
        Assert.notNull(firstFee, "firstFee 필수입니다.");

        this.housingType = housingType;
        this.roomNo = roomNo;
        this.personNumber = personNumber;
        this.exclusiveArea = exclusiveArea;
        this.commonArea = commonArea;
        this.roomCount = roomCount;
        this.floor = floor;
        this.hasElevator = hasElevator;
        this.heatingType = heatingType;
        this.firstDeposit = firstDeposit;
        this.secondDeposit = secondDeposit;
        this.thirdDeposit = thirdDeposit;
        this.firstFee = firstFee;
        this.secondFee = secondFee;
        this.thirdFee = thirdFee;
    }

    public HousingDetails update(HousingDetailsUpdateRequest housingDetailsPutRequest) {
        if (housingDetailsPutRequest.getRoomNo() != null) {
            this.roomNo = housingDetailsPutRequest.getRoomNo();
        }
        if (housingDetailsPutRequest.getPersonNumber() != null) {
            this.personNumber = housingDetailsPutRequest.getPersonNumber();
        }
        if (housingDetailsPutRequest.getExclusiveArea() != null) {
            this.exclusiveArea = housingDetailsPutRequest.getExclusiveArea();
        }
        if (housingDetailsPutRequest.getCommonArea() != null) {
            this.commonArea = housingDetailsPutRequest.getCommonArea();
        }
        if (housingDetailsPutRequest.getRoomCount() != null) {
            this.roomCount = housingDetailsPutRequest.getRoomCount();
        }
        if (housingDetailsPutRequest.getFirstDeposit() != null) {
            this.firstDeposit = housingDetailsPutRequest.getFirstDeposit();
        }
        if (housingDetailsPutRequest.getSecondDeposit() != null) {
            this.secondDeposit = housingDetailsPutRequest.getSecondDeposit();
        }
        if (housingDetailsPutRequest.getThirdDeposit() != null) {
            this.thirdDeposit = housingDetailsPutRequest.getThirdDeposit();
        }
        if (housingDetailsPutRequest.getFirstFee() != null) {
            this.firstFee = housingDetailsPutRequest.getFirstFee();
        }
        if (housingDetailsPutRequest.getSecondFee() != null) {
            this.secondFee = housingDetailsPutRequest.getSecondFee();
        }
        if (housingDetailsPutRequest.getThirdFee() != null) {
            this.thirdFee = housingDetailsPutRequest.getThirdFee();
        }
        return this;
    }


    public HousingDetails changeHousingType(HousingType housingType) {
        this.housingType = housingType;
        return this;
    }
}