package egovframework.domain.facility.entity;

import egovframework.domain.announce.entity.Announce;
import egovframework.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Point;

@Entity
@Getter
@NoArgsConstructor
public class Facility extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "facility_Category", nullable = false, length = 32)
    private String facilityCategory;

    @Column(name = "facility_code", nullable = false, length = 32)
    private String facilityCode;

    @Column(name = "facility_name", nullable = false, length = 255)
    private String facilityName;

    @Column(name = "road_addr", nullable = true, length = 255)
    private String roadAddr;

    @Column(name = "jibun_addr", nullable = true, length = 255)
    private String jibunAddr;

    @Column(name = "facility_coordinate", columnDefinition = "geometry(Point, 5186)", length = 255)
    private Point facilityCoordinate;

    public Facility(String facilityCategory, String facilityCode, String facilityName, String roadAddr, String jibunAddr,
        Point facilityCoordinate) {
        this.facilityCategory = facilityCategory;
        this.facilityCode = facilityCode;
        this.facilityName = facilityName;
        this.roadAddr = roadAddr;
        this.jibunAddr = jibunAddr;
        this.facilityCoordinate = facilityCoordinate;
    }
}
