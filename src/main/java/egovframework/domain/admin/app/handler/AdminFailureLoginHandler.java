package egovframework.domain.admin.app.handler;

import egovframework.global.errorcode.AdminErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminFailureLoginHandler implements AuthenticationFailureHandler {

    public void onAuthenticationFailure(
        HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
        throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        String message = AdminErrorCode.ADMIN_LOGIN_FAILED.getMessage();

        response.getWriter().write("""
                {
                  "message": "%s"
                }
            """.formatted(message)
        );
    }
}