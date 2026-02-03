package egovframework.domain.announce.entity;

import egovframework.domain.housing.entity.Housing;
import egovframework.global.entity.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

    @Enumerated(EnumType.STRING)
    private AnnounceOrg organization;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    @Column(unique = true)
    private Long code;

    @OneToMany(mappedBy = "announce", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Housing> housings = new ArrayList<>();

    public Announce(Long code, String name, String type, AnnounceOrg organization, LocalDateTime startDate,
        LocalDateTime endDate) {
        this.name = name;
        this.type = type;
        this.organization = organization;
        this.startDate = startDate;
        this.endDate = endDate;
        this.code = code;
    }

    public void changeStarDate(LocalDateTime startDateTime) {
        this.startDate = startDateTime;
    }

    public void changeEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public static Announce create(String name, String type, AnnounceOrg organization,
        LocalDateTime startDate, LocalDateTime endDate, Long code) {
        return new Announce(code, name, type, organization, startDate, endDate);
    }
}
