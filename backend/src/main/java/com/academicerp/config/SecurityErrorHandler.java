package com.academicerp.config;

import com.academicerp.exception.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Security errors happen BEFORE a controller is reached, so @RestControllerAdvice cannot catch them.
 * This class writes the same JSON error format for them:
 *   401 Unauthorized - not logged in (or session expired)
 *   403 Forbidden    - logged in, but the role is not allowed (e.g. STUDENT calling /api/admin/**)
 */
@Component
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public SecurityErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // Not logged in
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        writeError(response, 401, "Unauthorized", "Please log in with your registered Google account.",
                request.getRequestURI());
    }

    // Logged in, but not allowed
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        String message = "You do not have permission to access this resource.";
        if (accessDeniedException instanceof CsrfException) {
            message = "Your security token is missing or expired. Please refresh the page and try again.";
        }
        writeError(response, 403, "Forbidden", message, request.getRequestURI());
    }

    private void writeError(HttpServletResponse response, int status, String error, String message, String path)
            throws IOException {
        ErrorResponse body = new ErrorResponse(status, error, message, path);
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), body);
    }
}
