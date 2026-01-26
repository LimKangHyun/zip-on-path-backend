package egovframework.domain.admin.app.handler;

import egovframework.domain.admin.dao.AdminRepository;
import egovframework.domain.admin.entity.Admin;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminSuccessLoginHandler implements AuthenticationSuccessHandler {

    private final AdminRepository adminRepository;
    private final HttpSession httpSession;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
        Authentication authentication) {

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();

        Admin admin =
            adminRepository
                .findByUsername(username)
                .orElseThrow(() -> new RuntimeException("ADMIN_NOT_FOUND"));

        httpSession.setAttribute("ADMIN", admin);

        response.setStatus(HttpServletResponse.SC_OK); // 200
    }
}
