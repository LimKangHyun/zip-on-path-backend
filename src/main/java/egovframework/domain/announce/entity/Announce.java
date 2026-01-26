package egovframework.domain.announce.entity;

import egovframework.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor
public class Announce extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "type")
    private String type;

    @Column(name = "organization")
    private String organization;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    public Announce(String name, String type, String organization, LocalDate startDate, LocalDate endDate) {
        this.name = name;
        this.type = type;
        this.organization = organization;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void changeName(String name) {
        this.name = name;
    }

    public void changeType(String type) {
        this.type = type;
    }

    public void changeOrganization(String organization) {
        this.organization = organization;
    }

    public void changeStarDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void changeEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
