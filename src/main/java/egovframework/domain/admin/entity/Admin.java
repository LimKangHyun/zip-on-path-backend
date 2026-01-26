package egovframework.domain.admin.entity;

import egovframework.domain.admin.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private Admin(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public static Admin create(String username, String password, Role role) {
        return new Admin(username, password, role);
    }
}