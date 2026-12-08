package com.academicerp.controller;

import com.academicerp.config.AppUserPrincipal;
import com.academicerp.dto.MeResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tells React who is logged in.
 * Login itself is handled by Spring Security at /oauth2/authorization/google,
 * and logout at POST /api/auth/logout (see SecurityConfig).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // GET /api/auth/me -> 200 with user info, or 401 if not logged in
    @GetMapping("/me")
    public MeResponse getCurrentUser(@AuthenticationPrincipal AppUserPrincipal principal) {
        MeResponse response = new MeResponse();
        response.setUserId(principal.getUserId());
        response.setEmail(principal.getEmail());
        response.setFullName(principal.getFullName());
        response.setRole(principal.getRole().name());
        return response;
    }
}
