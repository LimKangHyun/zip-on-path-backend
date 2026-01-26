package egovframework.domain.admin.app;

import static org.junit.jupiter.api.Assertions.*;

import egovframework.domain.admin.dao.AdminRepository;
import egovframework.domain.admin.dto.UserRoleResponse;
import egovframework.domain.admin.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class AdminRoleServiceTest {

    @InjectMocks
    private AdminRoleService adminRoleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("관리자 계정일 경우, ADMIN 역할을 반환한다")
    void testGetCurrentRole_Admin() {
        UserDetails adminUser = User.builder()
            .username("admin")
            .password("encodedPassword")
            .roles("ADMIN")
            .build();

        UserRoleResponse response = adminRoleService.getCurrentRole(adminUser);

        assertEquals(Role.ADMIN, response.role());
    }

    @Test
    @DisplayName("UserDetails가 null일 경우, ANONYMOUS 역할을 반환")
    void testGetCurrentRole_Anonymous() {
        UserRoleResponse response = adminRoleService.getCurrentRole(null);
        assertEquals(Role.ANONYMOUS, response.role());
    }
}