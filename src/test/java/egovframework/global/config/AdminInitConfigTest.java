package egovframework.global.config;

import static org.mockito.Mockito.*;

import egovframework.domain.admin.dao.AdminRepository;
import egovframework.domain.admin.entity.Admin;
import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class AdminInitConfigTest {

    private adminInitConfig adminInitConfig;

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        adminInitConfig = new adminInitConfig(adminRepository, passwordEncoder);

        Field usernameField = adminInitConfig.getClass().getDeclaredField("adminUsername");
        usernameField.setAccessible(true);
        usernameField.set(adminInitConfig, "admin");

        Field passwordField = adminInitConfig.getClass().getDeclaredField("adminPassword");
        passwordField.setAccessible(true);
        passwordField.set(adminInitConfig, "password");
    }

    @Test
    @DisplayName("관리자 테이블이 비어 있을 때, 초기 관리자 계정을 생성")
    void testInitAdmin_whenRepositoryEmpty_savesAdmin() throws Exception {
        // given
        when(adminRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");

        // when
        adminInitConfig.initAdmin().run();

        // then
        verify(adminRepository).save(any(Admin.class));
    }

    @Test
    @DisplayName("관리자 테이블에 이미 계정이 있을 경우, 새로운 계정을 생성하지 않음")
    void testInitAdmin_whenRepositoryNotEmpty_doesNotSave() throws Exception {
        // given
        when(adminRepository.count()).thenReturn(1L);

        // when
        adminInitConfig.initAdmin().run();

        // then
        verify(adminRepository, never()).save(any(Admin.class));
    }
}