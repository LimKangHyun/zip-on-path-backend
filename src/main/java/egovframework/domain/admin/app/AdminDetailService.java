package egovframework.domain.admin.app;

import static egovframework.global.errorcode.AdminErrorCode.ADMIN_NOT_FOUND;

import egovframework.domain.admin.dao.AdminRepository;
import egovframework.domain.admin.entity.Admin;
import egovframework.global.errorcode.AdminErrorCode;
import egovframework.global.errorcode.CustomException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminDetailService implements UserDetailsService {

    private final AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Admin admin = adminRepository.findByUsername(username)
            .orElseThrow(() -> new CustomException(AdminErrorCode.ADMIN_NOT_FOUND));

        return User.builder()
            .username(admin.getUsername())
            .password(admin.getPassword())
            .roles("ADMIN")
            .build();
    }
}
