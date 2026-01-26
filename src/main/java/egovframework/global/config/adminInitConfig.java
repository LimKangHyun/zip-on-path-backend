package egovframework.global.config;

import egovframework.domain.admin.dao.AdminRepository;
import egovframework.domain.admin.entity.Admin;
import egovframework.domain.admin.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class adminInitConfig {

    private final AdminRepository adminRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${ADMIN_USERNAME}")
    private String adminUsername;

    @Value("${ADMIN_PASSWORD}")
    private String adminPassword;

    @Bean
    public CommandLineRunner initAdmin() {
        return args -> {
            if (adminRepository.count() == 0) {
                Admin admin = Admin.create(adminUsername, passwordEncoder.encode(adminPassword),
                    Role.ADMIN);
                adminRepository.save(admin);
            }
        };
    }
}
