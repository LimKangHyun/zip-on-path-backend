package egovframework.domain.report.entity;

import egovframework.domain.housing.entity.Housing;
import egovframework.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Report extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "housing_id")
    private Housing housing;

    private String type;

    @Column(nullable = false)
    private boolean resolved = false;

    @Column(columnDefinition = "TEXT")
    private String reason;

    public void resolve() {
        this.resolved = true;
    }

    public Long getHousingId() {
        return housing != null ? housing.getId() : null;
    }

    public Report(Housing housing, String type, boolean resolved, String reason ){
        this.housing = housing;
        this.type = type;
        this.resolved = resolved;
        this.reason = reason;
    }
}
