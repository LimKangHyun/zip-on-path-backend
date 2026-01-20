package egovframework.domain.announce.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Null;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.Generated;
import org.springframework.boot.autoconfigure.web.WebProperties;

@Entity
@Getter
@RequiredArgsConstructor
public class Announce {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
}
