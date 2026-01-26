package egovframework.domain.admin.app;

import egovframework.domain.admin.dto.UserRoleResponse;
import egovframework.domain.admin.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminLoginService {

    public UserRoleResponse getCurrentRole(UserDetails userDetails) {
        Role role = extractRole(userDetails);
        return UserRoleResponse.fromRole(role);
    }

    private Role extractRole(UserDetails userDetails) {
        if (userDetails == null) {
            return Role.ANONYMOUS;
        }

        boolean isAdmin = userDetails.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_" + Role.ADMIN.name()));

        return isAdmin ? Role.ADMIN : Role.USER;
    }

}
