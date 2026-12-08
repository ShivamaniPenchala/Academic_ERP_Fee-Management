package com.academicerp.config;

import com.academicerp.entity.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** After a successful Google login, send the user to the React dashboard that matches their role. */
@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final String frontendUrl;

    public OAuth2LoginSuccessHandler(@Value("${app.frontend-url}") String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        AppUserPrincipal user = (AppUserPrincipal) authentication.getPrincipal();

        String targetPage = "/student/dashboard";
        if (user.getRole() == Role.ADMIN) {
            targetPage = "/admin/dashboard";
        }
        response.sendRedirect(frontendUrl + targetPage);
    }
}
