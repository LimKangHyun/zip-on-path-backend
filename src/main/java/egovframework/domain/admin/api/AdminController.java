package egovframework.domain.admin.api;

import egovframework.domain.admin.app.AdminRoleService;
import egovframework.domain.admin.dto.UserRoleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AdminController {

    private final AdminRoleService adminLoginService;

    @GetMapping("/me")
    public UserRoleResponse me(@AuthenticationPrincipal UserDetails userDetails) {
        return adminLoginService.getCurrentRole(userDetails);
    }
}
