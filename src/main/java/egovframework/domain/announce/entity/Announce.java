package egovframework.domain.announce.entity;

import egovframework.domain.housing.entity.Housing;
import egovframework.global.entity.BaseEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor
public class Announce extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "announce_name")
    private String name;

    private String type;

    private String organization;

    private LocalDate startDate;

    private LocalDate endDate;

    @OneToMany(mappedBy = "announce", fetch = FetchType.LAZY)
    private List<Housing> housings = new ArrayList<>();

    public Announce(String name, String type, String organization, LocalDate startDate,
        LocalDate endDate) {
        this.name = name;
        this.type = type;
        this.organization = organization;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void changeStarDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void changeEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
